import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import BooksPage from './pages/BooksPage.jsx';
import PatronsPage from './pages/PatronsPage.jsx';
import LoansPage from './pages/LoansPage.jsx';

export default function App() {
  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand__mark">❦</span>
          <div>
            <div className="brand__name">Athenaeum</div>
            <div className="brand__sub">Library Management</div>
          </div>
        </div>
        <nav className="nav">
          <NavLink to="/books" className="nav__link">
            <span className="nav__icon">▤</span> Catalogue
          </NavLink>
          <NavLink to="/patrons" className="nav__link">
            <span className="nav__icon">◍</span> Patrons
          </NavLink>
          <NavLink to="/loans" className="nav__link">
            <span className="nav__icon">⇄</span> Lending
          </NavLink>
        </nav>
        <div className="sidebar__foot">
          <span className="dot" /> REST API · PostgreSQL
        </div>
      </aside>

      <main className="content">
        <Routes>
          <Route path="/" element={<Navigate to="/books" replace />} />
          <Route path="/books" element={<BooksPage />} />
          <Route path="/patrons" element={<PatronsPage />} />
          <Route path="/loans" element={<LoansPage />} />
        </Routes>
      </main>
    </div>
  );
}
