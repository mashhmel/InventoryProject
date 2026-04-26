import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { formatCurrency, totalValue } from '../utils/helpers';
import ProductTable from './ProductTable';
import HistoryPanel from './HistoryPanel';
import Modal from './Modal';
import ProductForm from './ProductForm';
import RestockForm from './RestockForm';
import styles from './Dashboard.module.css';

export default function Dashboard() {
  const { currentUser, logout, getProducts } = useApp();
  const products = getProducts();
  const [tab, setTab] = useState('products');
  const [modal, setModal] = useState(null); // null | 'add' | 'restock' | {edit: product}

  const totalVal  = products.reduce((s, p) => s + totalValue(p), 0);
  const lowStock  = products.filter(p => p.quantity <= 10).length;
  const categories = new Set(products.map(p => p.category)).size;

  const closeModal = () => setModal(null);

  return (
    <div className={styles.layout}>
      {/* ── Sidebar ── */}
      <aside className={styles.sidebar}>
        <div className={styles.sidebarTop}>
          <div className={styles.logo}><span>▦</span> InventoryOS</div>

          <nav className={styles.nav}>
            <button className={tab === 'products' ? styles.navItemActive : styles.navItem} onClick={() => setTab('products')}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><rect x="2" y="3" width="20" height="14" rx="2"/><path d="M8 21h8M12 17v4"/></svg>
              Products
            </button>
            <button className={tab === 'history' ? styles.navItemActive : styles.navItem} onClick={() => setTab('history')}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 8v4l3 3"/><circle cx="12" cy="12" r="10"/></svg>
              History
            </button>
          </nav>
        </div>

        <div className={styles.sidebarActions}>
          <button className={styles.btnAccent} onClick={() => setModal('add')}>+ Add product</button>
          <button className={styles.btnGhost}  onClick={() => setModal('restock')}>Restock</button>
          <div className={styles.userRow}>
            <div className={styles.avatar}>{currentUser.username[0].toUpperCase()}</div>
            <div className={styles.userInfo}>
              <span className={styles.userName}>{currentUser.username}</span>
              <span className={styles.userId}>ID: {currentUser.id}</span>
            </div>
            <button className={styles.logoutBtn} onClick={logout} title="Log out">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
            </button>
          </div>
        </div>
      </aside>

      {/* ── Main ── */}
      <main className={styles.main}>
        {/* Stats */}
        <div className={styles.stats}>
          <Stat label="Products"    value={products.length} />
          <Stat label="Total value" value={formatCurrency(totalVal)} accent />
          <Stat label="Low stock"   value={lowStock}   warn={lowStock > 0} />
          <Stat label="Categories"  value={categories} />
        </div>

        {tab === 'products' && <ProductTable onEdit={(p) => setModal({ edit: p })} />}
        {tab === 'history'  && <HistoryPanel />}
      </main>

      {/* ── Modals ── */}
      {modal === 'add' && (
        <Modal title="Add product" onClose={closeModal}>
          <ProductForm onClose={closeModal} />
        </Modal>
      )}
      {modal === 'restock' && (
        <Modal title="Restock product" onClose={closeModal}>
          <RestockForm onClose={closeModal} />
        </Modal>
      )}
      {modal?.edit && (
        <Modal title="Edit product" onClose={closeModal}>
          <ProductForm product={modal.edit} onClose={closeModal} />
        </Modal>
      )}
    </div>
  );
}

function Stat({ label, value, accent, warn }) {
  return (
    <div className={`${styles.stat} ${accent ? styles.statAccent : ''} ${warn ? styles.statWarn : ''}`}>
      <span className={styles.statLabel}>{label}</span>
      <span className={styles.statValue}>{value}</span>
    </div>
  );
}
