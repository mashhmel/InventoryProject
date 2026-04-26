/**
 * Simple hash that reproduces the Java project's password hashing.
 * The Java FileManager uses a basic djb2-style hash stored as 8-char hex.
 */
export function hashPassword(str) {
  let h = 0;
  for (let i = 0; i < str.length; i++) {
    h = (Math.imul(31, h) + str.charCodeAt(i)) | 0;
  }
  return (h >>> 0).toString(16).padStart(8, '0');
}

export function formatCurrency(value) {
  return '$' + Number(value).toFixed(2);
}

export function totalValue(product) {
  return product.price * product.quantity;
}
