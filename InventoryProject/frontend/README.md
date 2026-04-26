# InventoryOS — React Frontend

A full React UI for the Java Inventory Management backend project.

---

## Quick Start

```bash
cd inventory-ui
npm install
npm start
```

Opens at http://localhost:3000

**Demo credentials:** User ID `001` · Password `test`

---

## File Structure

```
inventory-ui/
├── public/
│   └── index.html              # HTML shell + Google Fonts import
├── src/
│   ├── index.js                # React entry point
│   ├── index.css               # Global CSS variables (design tokens)
│   ├── App.jsx                 # Root: routes between Auth and Dashboard
│   │
│   ├── context/
│   │   └── AppContext.jsx      # Global state: users, inventories, history
│   │
│   ├── data/
│   │   └── seed.js             # Mirrors data/ files from the Java project
│   │
│   ├── utils/
│   │   └── helpers.js          # hashPassword(), formatCurrency(), totalValue()
│   │
│   └── components/
│       ├── AuthScreen.jsx      # Login + Register forms
│       ├── AuthScreen.module.css
│       ├── Dashboard.jsx       # Sidebar, stats, tab switcher
│       ├── Dashboard.module.css
│       ├── ProductTable.jsx    # Table with search, filter, sort
│       ├── ProductTable.module.css
│       ├── ProductForm.jsx     # Add / Edit product modal form
│       ├── RestockForm.jsx     # Restock modal form
│       ├── Form.module.css     # Shared form styles
│       ├── Modal.jsx           # Reusable modal wrapper
│       ├── Modal.module.css
│       ├── HistoryPanel.jsx    # Action log (ADD/UPDATE/REMOVE/RESTOCK)
│       └── HistoryPanel.module.css
└── package.json
```

---

## How to Integrate with Your Java Backend in Visual Studio (Code)

### Recommended Project Layout

```
InventoryProject/                   ← root workspace folder
│
├── backend/                        ← your existing Java project (paste it here)
│   ├── src/
│   │   └── inventory/
│   │       ├── Main.java
│   │       ├── Inventory.java
│   │       ├── Product.java
│   │       ├── User.java
│   │       ├── FileManager.java
│   │       ├── InventoryManager.java
│   │       ├── ActionStack.java
│   │       └── ProductLinkedList.java
│   └── data/
│       ├── users.txt
│       ├── products_001.txt
│       └── history_001.txt
│
└── frontend/                       ← this React app (rename inventory-ui → frontend)
    ├── public/
    ├── src/
    └── package.json
```

### Step-by-Step Setup in VS Code

1. **Open the root folder in VS Code**
   - File → Open Folder → select `InventoryProject/`

2. **Install the recommended VS Code extensions**
   - Extension Pack for Java (Microsoft)
   - ES7+ React/Redux/React-Native snippets
   - Prettier – Code formatter

3. **Run the Java backend**
   - Open any `.java` file → VS Code detects it and shows "Run" above `main()`
   - Click **Run** on `backend/src/inventory/Main.java`
   - Or use the terminal: `cd backend && javac src/inventory/*.java && java -cp src inventory.Main`

4. **Run the React frontend** (separate terminal)
   ```bash
   cd frontend
   npm install
   npm start
   ```

5. **Connect them with a REST API (optional upgrade path)**
   - Add a Spring Boot dependency to the backend
   - Expose endpoints like `GET /api/products`, `POST /api/products`, etc.
   - In `src/context/AppContext.jsx`, replace the in-memory state calls with `fetch()` calls to those endpoints

---

## Current State vs. Full Stack

| Feature              | Current (in-memory) | With Java REST API       |
|----------------------|---------------------|--------------------------|
| Login / Register     | ✅ simulated        | Read from `users.txt`    |
| Add / Edit / Remove  | ✅ simulated        | Write to `products_*.txt`|
| Restock              | ✅ simulated        | Calls `Inventory.restock`|
| History log          | ✅ simulated        | Read from `history_*.txt`|
| Data persists        | ❌ (refresh resets) | ✅ files saved to disk   |
