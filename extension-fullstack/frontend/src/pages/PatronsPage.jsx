import { useEffect, useState } from 'react';
import { api } from '../api/client.js';
import { useToast } from '../context/ToastContext.jsx';
import Modal from '../components/Modal.jsx';
import Spinner from '../components/Spinner.jsx';
import EmptyState from '../components/EmptyState.jsx';

export default function PatronsPage() {
  const toast = useToast();
  const [patrons, setPatrons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({ name: '', email: '' });
  const [historyFor, setHistoryFor] = useState(null);
  const [history, setHistory] = useState([]);

  const load = async () => {
    setLoading(true);
    try {
      setPatrons(await api.listPatrons());
    } catch (e) {
      toast.error(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const openAdd = () => { setEditing(null); setForm({ name: '', email: '' }); setModalOpen(true); };
  const openEdit = (p) => { setEditing(p); setForm({ name: p.name, email: p.email }); setModalOpen(true); };

  const submit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await api.updatePatron(editing.id, form);
        toast.success('Patron updated');
      } else {
        await api.addPatron(form);
        toast.success('Patron registered');
      }
      setModalOpen(false);
      load();
    } catch (err) {
      toast.error(err.message);
    }
  };

  const openHistory = async (p) => {
    setHistoryFor(p);
    try {
      setHistory(await api.patronHistory(p.id));
    } catch (err) {
      toast.error(err.message);
    }
  };

  const initials = (name) => name.split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase();

  return (
    <>
      <header className="page-head">
        <div>
          <h1>Patrons</h1>
          <p className="muted">{patrons.length} registered member{patrons.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn btn--primary" onClick={openAdd}>+ Add Patron</button>
      </header>

      {loading ? <Spinner label="Loading patrons…" /> :
        patrons.length === 0 ? <EmptyState icon="◍" title="No patrons yet" hint="Register your first member to start lending." /> :
        <div className="patron-grid">
          {patrons.map((p) => (
            <article key={p.id} className="patron-card">
              <div className="avatar">{initials(p.name)}</div>
              <div className="patron-card__body">
                <h3>{p.name}</h3>
                <p className="muted">{p.email}</p>
                <p className="patron-card__id">{p.id}</p>
              </div>
              <div className="patron-card__actions">
                <button className="btn btn--ghost" onClick={() => openHistory(p)}>History</button>
                <button className="btn btn--ghost" onClick={() => openEdit(p)}>Edit</button>
              </div>
            </article>
          ))}
        </div>}

      {modalOpen && (
        <Modal title={editing ? 'Edit Patron' : 'Add Patron'} onClose={() => setModalOpen(false)}>
          <form className="form" onSubmit={submit}>
            <label>Full name
              <input required value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })} />
            </label>
            <label>Email
              <input required type="email" value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </label>
            <div className="form-actions">
              <button type="button" className="btn btn--ghost" onClick={() => setModalOpen(false)}>Cancel</button>
              <button type="submit" className="btn btn--primary">{editing ? 'Save changes' : 'Register'}</button>
            </div>
          </form>
        </Modal>
      )}

      {historyFor && (
        <Modal title={`Borrowing history · ${historyFor.name}`} onClose={() => setHistoryFor(null)}>
          {history.length === 0 ? (
            <EmptyState icon="⇄" title="No loans on record" hint="This patron hasn't borrowed anything yet." />
          ) : (
            <ul className="history-list">
              {history.map((l) => (
                <li key={l.id} className="history-item">
                  <div>
                    <strong>{l.bookTitle}</strong>
                    <span className="muted"> · out {l.checkoutDate}</span>
                  </div>
                  <span className={`pill ${l.active ? (l.overdue ? 'pill--out' : 'pill--in') : 'pill--muted'}`}>
                    {l.active ? (l.overdue ? 'Overdue' : 'On loan') : `Returned ${l.returnDate}`}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </Modal>
      )}
    </>
  );
}
