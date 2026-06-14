import { useEffect, useState } from 'react';
import { api } from '../api/client.js';
import { useToast } from '../context/ToastContext.jsx';
import Modal from '../components/Modal.jsx';
import Spinner from '../components/Spinner.jsx';
import EmptyState from '../components/EmptyState.jsx';

const blank = { isbn: '', title: '', author: '', publicationYear: 2024, genre: '', totalCopies: 1 };

export default function BooksPage() {
  const toast = useToast();
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [query, setQuery] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(blank);

  const load = async (q = '') => {
    setLoading(true);
    try {
      setBooks(await api.listBooks(q));
    } catch (e) {
      toast.error(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  useEffect(() => {
    const t = setTimeout(() => load(query), 250);
    return () => clearTimeout(t);
  }, [query]);

  const openAdd = () => { setEditing(null); setForm(blank); setModalOpen(true); };
  const openEdit = (b) => {
    setEditing(b);
    setForm({ isbn: b.isbn, title: b.title, author: b.author,
      publicationYear: b.publicationYear, genre: b.genre || '', totalCopies: b.totalCopies });
    setModalOpen(true);
  };

  const submit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await api.updateBook(editing.isbn, {
          title: form.title, author: form.author,
          publicationYear: Number(form.publicationYear),
          genre: form.genre, totalCopies: Number(form.totalCopies),
        });
        toast.success('Book updated');
      } else {
        await api.addBook({ ...form,
          publicationYear: Number(form.publicationYear),
          totalCopies: Number(form.totalCopies) });
        toast.success('Book added to catalogue');
      }
      setModalOpen(false);
      load(query);
    } catch (err) {
      toast.error(err.message);
    }
  };

  const remove = async (b) => {
    if (!confirm(`Remove "${b.title}" from the catalogue?`)) return;
    try {
      await api.deleteBook(b.isbn);
      toast.success('Book removed');
      load(query);
    } catch (err) {
      toast.error(err.message);
    }
  };

  return (
    <>
      <header className="page-head">
        <div>
          <h1>Catalogue</h1>
          <p className="muted">{books.length} title{books.length !== 1 ? 's' : ''} in the collection</p>
        </div>
        <button className="btn btn--primary" onClick={openAdd}>+ Add Book</button>
      </header>

      <div className="search">
        <span className="search__icon">⌕</span>
        <input
          placeholder="Search by title, author, ISBN or genre…"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      {loading ? <Spinner label="Loading catalogue…" /> :
        books.length === 0 ? <EmptyState icon="▤" title="No books found" hint="Try a different search or add a new title." /> :
        <div className="card-grid">
          {books.map((b) => {
            const out = b.availableCopies === 0;
            return (
              <article key={b.isbn} className="book-card">
                <div className="book-card__top">
                  <span className={`pill ${out ? 'pill--out' : 'pill--in'}`}>
                    {out ? 'All on loan' : `${b.availableCopies}/${b.totalCopies} available`}
                  </span>
                  {b.genre && <span className="genre-tag">{b.genre}</span>}
                </div>
                <h3 className="book-card__title">{b.title}</h3>
                <p className="book-card__author">{b.author} · {b.publicationYear}</p>
                <p className="book-card__isbn">ISBN {b.isbn}</p>
                <div className="book-card__actions">
                  <button className="btn btn--ghost" onClick={() => openEdit(b)}>Edit</button>
                  <button className="btn btn--danger-ghost" onClick={() => remove(b)}>Remove</button>
                </div>
              </article>
            );
          })}
        </div>}

      {modalOpen && (
        <Modal title={editing ? 'Edit Book' : 'Add Book'} onClose={() => setModalOpen(false)}>
          <form className="form" onSubmit={submit}>
            <label>ISBN
              <input required disabled={!!editing} value={form.isbn}
                onChange={(e) => setForm({ ...form, isbn: e.target.value })} />
            </label>
            <label>Title
              <input required value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })} />
            </label>
            <label>Author
              <input required value={form.author}
                onChange={(e) => setForm({ ...form, author: e.target.value })} />
            </label>
            <div className="form-row">
              <label>Year
                <input type="number" value={form.publicationYear}
                  onChange={(e) => setForm({ ...form, publicationYear: e.target.value })} />
              </label>
              <label>Copies
                <input type="number" min="1" value={form.totalCopies}
                  onChange={(e) => setForm({ ...form, totalCopies: e.target.value })} />
              </label>
            </div>
            <label>Genre
              <input value={form.genre}
                onChange={(e) => setForm({ ...form, genre: e.target.value })} />
            </label>
            <div className="form-actions">
              <button type="button" className="btn btn--ghost" onClick={() => setModalOpen(false)}>Cancel</button>
              <button type="submit" className="btn btn--primary">{editing ? 'Save changes' : 'Add book'}</button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
