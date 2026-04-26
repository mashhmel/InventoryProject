import React from 'react';
import { useApp } from '../context/AppContext';
import styles from './HistoryPanel.module.css';

const ACTION_META = {
  ADD:     { color: 'green',  icon: '+' },
  REMOVE:  { color: 'red',   icon: '−' },
  UPDATE:  { color: 'blue',  icon: '✎' },
  RESTOCK: { color: 'orange',icon: '↑' },
};

function parseAction(line) {
  const colon = line.indexOf(':');
  const tag   = colon !== -1 ? line.slice(0, colon).trim() : 'INFO';
  const rest  = colon !== -1 ? line.slice(colon + 1).trim() : line;
  return { tag, rest };
}

export default function HistoryPanel() {
  const { getHistory } = useApp();
  const history = getHistory();

  if (!history.length) {
    return <div className={styles.empty}>No actions recorded yet. Start by adding a product!</div>;
  }

  return (
    <div className={styles.panel}>
      <div className={styles.header}>
        <span className={styles.headerTitle}>Action log</span>
        <span className={styles.headerCount}>{history.length} entries</span>
      </div>
      <div className={styles.list}>
        {[...history].reverse().map((line, i) => {
          const { tag, rest } = parseAction(line);
          const meta = ACTION_META[tag] || { color: 'default', icon: '·' };
          return (
            <div key={i} className={`${styles.item} ${styles[meta.color]}`}>
              <span className={styles.icon}>{meta.icon}</span>
              <span className={styles.tag}>{tag}</span>
              <span className={styles.rest}>{rest}</span>
              <span className={styles.index}>#{history.length - i}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}
