import React, { useState, useMemo } from 'react';
import { useApp } from '../context/AppContext';
import { formatCurrency, totalValue } from '../utils/helpers';
import styles from './ProductTable.module.css';

const STOCK_STATUS = (qty) =>
  qty === 0 ? { label: 'Out of stock', cls: 'danger' }
  : qty <= 10 ? { label: 'Low stock',   cls: 'warn' }
  : { label: 'In stock', cls: 'ok' };

export default function ProductTable({ onEdit }) {
  const { getProducts, removeProduct } = useApp();
  const products = getProducts();

  const [search,    setSearch]    = useState('');
  const [catFilter, setCatFilter] = useState('');
  const [stockFilter, setStockFilter] = useState('');
  const [sortKey, setSortKey]     = useState('name');
  const [sortDir, setSortDir]     = useState('asc');

  const categories = useMemo(() =>
    [...new Set(products.map(p => p.category))].sort(),
  [products]);

  const filtered = useMemo(() => {
    const kw = search.toLowerCase();
    return products
      .filter(p => {
        if (kw && ![p.name, p.category, p.productId].some(v => v.toLowerCase().includes(kw))) return false;
        if (catFilter && p.category !== catFilter) return false;
        if (stockFilter === 'low'  && p.quantity > 10) return false;
        if (stockFilter === 'ok'   && p.quantity <= 10) return false;
        if (stockFilter === 'out'  && p.quantity !== 0) return false;
        return true;
      })
      .sort((a, b) => {
        let va = a[sortKey], vb = b[sortKey];
        if (typeof va === 'string') va = va.toLowerCase();
        if (typeof vb === 'string') vb = vb.toLowerCase();
        return sortDir === 'asc' ? (va > vb ? 1 : -1) : (va < vb ? 1 : -1);
      });
  }, [products, search, catFilter, stockFilter, sortKey, sortDir]);

  const toggleSort = (key) => {
    if (sortKey === key) setSortDir(d => d === 'asc' ? 'desc' : 'asc');
    else { setSortKey(key); setSortDir('asc'); }
  };

  const handleRemove = (p) => {
    if (window.confirm(`Remove "${p.name}" (${p.productId})?`)) removeProduct(p.productId);
  };

  const SortIcon = ({ k }) => sortKey !== k ? <span className={styles.sortIcon}>↕</span>
    : <span className={`${styles.sortIcon} ${styles.sortActive}`}>{sortDir === 'asc' ? '↑' : '↓'}</span>;

  return (
    <div className={styles.wrap}>
      {/* Toolbar */}
      <div className={styles.toolbar}>
        <input
          className={styles.search}
          placeholder="Search by name, ID, or category…"
          value={search}
          onChange={e => setSearch(e.target.value)}
        />
        <select className={styles.select} value={catFilter} onChange={e => setCatFilter(e.target.value)}>
          <option value="">All categories</option>
          {categories.map(c => <option key={c} value={c}>{c}</option>)}
        </select>
        <select className={styles.select} value={stockFilter} onChange={e => setStockFilter(e.target.value)}>
          <option value="">All stock</option>
          <option value="ok">In stock</option>
          <option value="low">Low stock (≤10)</option>
          <option value="out">Out of stock</option>
        </select>
      </div>

      {/* Table */}
      <div className={styles.tableWrap}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th className={styles.th} onClick={() => toggleSort('productId')}>ID <SortIcon k="productId"/></th>
              <th className={styles.th} onClick={() => toggleSort('name')}>Name <SortIcon k="name"/></th>
              <th className={styles.th} onClick={() => toggleSort('category')}>Category <SortIcon k="category"/></th>
              <th className={styles.th} onClick={() => toggleSort('price')}>Price <SortIcon k="price"/></th>
              <th className={styles.th} onClick={() => toggleSort('quantity')}>Qty <SortIcon k="quantity"/></th>
              <th className={styles.th}>Value</th>
              <th className={styles.th}>Status</th>
              <th className={styles.th}></th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(p => {
              const status = STOCK_STATUS(p.quantity);
              return (
                <tr key={p.productId} className={styles.row}>
                  <td className={`${styles.td} ${styles.mono}`}>{p.productId}</td>
                  <td className={`${styles.td} ${styles.bold}`}>{p.name}</td>
                  <td className={styles.td}><span className={styles.catTag}>{p.category}</span></td>
                  <td className={styles.td}>{formatCurrency(p.price)}</td>
                  <td className={styles.td}>{p.quantity}</td>
                  <td className={`${styles.td} ${styles.muted}`}>{formatCurrency(totalValue(p))}</td>
                  <td className={styles.td}>
                    <span className={`${styles.badge} ${styles[status.cls]}`}>{status.label}</span>
                  </td>
                  <td className={styles.td}>
                    <div className={styles.actions}>
                      <button className={styles.actEdit}   onClick={() => onEdit(p)}>Edit</button>
                      <button className={styles.actRemove} onClick={() => handleRemove(p)}>Remove</button>
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
        {filtered.length === 0 && (
          <div className={styles.empty}>
            {products.length === 0 ? 'No products yet — add one to get started.' : 'No products match your filters.'}
          </div>
        )}
      </div>

      <div className={styles.footer}>
        Showing {filtered.length} of {products.length} product{products.length !== 1 ? 's' : ''}
      </div>
    </div>
  );
}
