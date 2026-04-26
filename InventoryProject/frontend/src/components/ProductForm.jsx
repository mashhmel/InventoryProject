import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import styles from './Form.module.css';

export default function ProductForm({ product, onClose }) {
  const { addProduct, updateProduct } = useApp();
  const isEdit = !!product;

  const [form, setForm] = useState({
    productId: product?.productId || '',
    name:      product?.name      || '',
    category:  product?.category  || '',
    price:     product?.price     != null ? String(product.price)    : '',
    quantity:  product?.quantity  != null ? String(product.quantity) : '',
  });
  const [error, setError] = useState('');

  const set = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }));

  const validate = () => {
    if (!form.productId.trim()) return 'Product ID is required.';
    if (!form.name.trim())      return 'Name is required.';
    if (!form.category.trim())  return 'Category is required.';
    const price = parseFloat(form.price);
    const qty   = parseInt(form.quantity, 10);
    if (isNaN(price) || price < 0)  return 'Price must be a non-negative number.';
    if (isNaN(qty)   || qty < 0)    return 'Quantity must be a non-negative integer.';
    return null;
  };

  const handleSave = () => {
    const err = validate();
    if (err) { setError(err); return; }
    const payload = {
      productId: form.productId.trim(),
      name:      form.name.trim(),
      category:  form.category.trim(),
      price:     parseFloat(form.price),
      quantity:  parseInt(form.quantity, 10),
    };
    try {
      isEdit ? updateProduct(payload.productId, payload) : addProduct(payload);
      onClose();
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <div className={styles.form}>
      <Field label="Product ID" value={form.productId} onChange={set('productId')} placeholder="e.g. P-001" disabled={isEdit} />
      <Field label="Name"       value={form.name}      onChange={set('name')}      placeholder="Product name" />
      <Field label="Category"   value={form.category}  onChange={set('category')}  placeholder="e.g. Electronics" />
      <div className={styles.row}>
        <Field label="Price ($)"  value={form.price}    onChange={set('price')}    placeholder="0.00" type="number" min="0" step="0.01" />
        <Field label="Quantity"   value={form.quantity} onChange={set('quantity')} placeholder="0"    type="number" min="0" step="1" />
      </div>
      {error && <p className={styles.error}>{error}</p>}
      <div className={styles.footer}>
        <button className={styles.cancel} onClick={onClose}>Cancel</button>
        <button className={styles.save}   onClick={handleSave}>{isEdit ? 'Save changes' : 'Add product'}</button>
      </div>
    </div>
  );
}

function Field({ label, value, onChange, placeholder, type = 'text', disabled, min, step }) {
  return (
    <label className={styles.label}>
      {label}
      <input
        className={styles.input}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        disabled={disabled}
        min={min}
        step={step}
      />
    </label>
  );
}
