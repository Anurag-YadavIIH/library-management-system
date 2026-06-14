import { useEffect, useState } from 'react';
import { api } from '../api/client.js';
import { useToast } from '../context/ToastContext.jsx';
import Modal from '../components/Modal.jsx';
import Spinner from '../components/Spinner.jsx';
import EmptyState from '../components/EmptyState.jsx';

export default function LoansPage() {
  const toast = useToast();
  const [loans, setLoans] = useState([]);
  const [books, setBooks] = useState([]);
  const [patrons, setPatrons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('active');
  const [modalOpen, setModalOpen] = useState(false);
  const [sel, setSel] = useState({ isbn: '', patronId: '' });

  const load = async () => {
    setLoading(true);
    try {
      const [l, b, p] = await Promise.all([api.listLoans(), api.listBooks(), api.listPatrons()]);
      setLoans(l); setBooks(b); setPatrons(p);
    } catch (e) {
      toast.error(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const checkout = async (e) => {
    e.preventDefault();
    if (!sel.isbn || !sel.patronId) return toast.error('Pick a book and a patron');
    try {
      await api.checkout(sel.isbn, sel.patronId);
      toast.success('Book checked out');
      setModalOpen(false);
      setSel({ isbn: '', patronId: '' });
      load();
    } catch (err) {
      toast.error(err.message);
    }
  };

  const doReturn = async (loan) => {
    try {
      await api.returnLoan(loan.id);
      toast.success(`"${loan.bookTitle}" returned`);
      load();
    } catch (err) {
      toast.error(err.message);
    }
  };

  const shown = loans.filter((l) =>
    filter === 'all' ? true : filter === 'active' ? l.active : !l.active);
  const activeCount = loans.filter((l) => l.active).length;
  const overdueCount = loans.filter((l) => l.overdue).length;
  const availableBooks = books.filter((b) => b.availableCopies > 0);

  return (
    <>
      <header className="page-head">
        <div>
          <h1>Lending</h1>
          <p className="muted">{activeCount} active · {overdueCount} overdue</p>
        </div>
        <button className="btn btn--primary" onClick={() => setModalOpen(true)}>+ Checkout</button>
      </header>

      <div className="stat-row">
        <div className="stat"><span className="stat__num">{loans.length}</span><span className="stat__label">Total loans</span></div>
        <div className="stat"><span className="stat__num">{activeCount}</span><span className="stat__label">On loan</span></div>
        <div className="stat stat--alert"><span className="stat__num">{overdueCount}</span><span className="stat__label">Overdue</span></div>
      </div>

      <div className="tabs">
        {['active', 'all', 'returned'].map((f) => (
          <button key={f} className={`tab ${filter === f ? 'tab--on' : ''}`} onClick={() => setFilter(f)}>
            {f[0].toUpperCase() + f.slice(1)}
          </button>
        ))}
      </div>

      {loading ? <Spinner label="Loading loans…" /> :
        shown.length === 0 ? <EmptyState icon="⇄" title="Nothing here" hint="No loans match this filter." /> :
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>Book</th><th>Patron</th><th>Out</th><th>Due</th><th>Status</th><th></th></tr>
            </thead>
            <tbody>
              {shown.map((l) => (
                <tr key={l.id}>
                  <td className="td-strong">{l.bookTitle}</td>
                  <td>{l.patronName}</td>
                  <td className="muted">{l.checkoutDate}</td>
                  <td className="muted">{l.dueDate}</td>
                  <td>
                    <span className={`pill ${l.active ? (l.overdue ? 'pill--out' : 'pill--in') : 'pill--muted'}`}>
                      {l.active ? (l.overdue ? 'Overdue' : 'On loan') : 'Returned'}
                    </span>
                  </td>
                  <td className="td-right">
                    {l.active && <button className="btn btn--ghost" onClick={() => doReturn(l)}>Return</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>}

      {modalOpen && (
        <Modal title="Checkout a Book" onClose={() => setModalOpen(false)}>
          <form className="form" onSubmit={checkout}>
            <label>Book
              <select value={sel.isbn} onChange={(e) => setSel({ ...sel, isbn: e.target.value })}>
                <option value="">Select an available book…</option>
                {availableBooks.map((b) => (
                  <option key={b.isbn} value={b.isbn}>{b.title} ({b.availableCopies} left)</option>
                ))}
              </select>
            </label>
            <label>Patron
              <select value={sel.patronId} onChange={(e) => setSel({ ...sel, patronId: e.target.value })}>
                <option value="">Select a patron…</option>
                {patrons.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
            </label>
            <div className="form-actions">
              <button type="button" className="btn btn--ghost" onClick={() => setModalOpen(false)}>Cancel</button>
              <button type="submit" className="btn btn--primary">Checkout</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
