# InventoryProject

Full-stack Inventory Management System — Java backend + React frontend.

```
InventoryProject/
├── backend/          Java CLI inventory system
│   ├── src/
│   │   ├── Main.java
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
│       ├── products_676767.txt
│       ├── history_001.txt
│       └── history_676767.txt
│
└── frontend/         React UI
    ├── public/
    └── src/
        ├── App.jsx
        ├── context/AppContext.jsx
        ├── components/
        └── utils/
```

## Running the backend (Java)
Open `backend/src/inventory/Main.java` in VS Code and click **Run**, or:
```bash
cd backend
javac -d out src/inventory/*.java src/Main.java
java -cp out inventory.Main
```

## Running the frontend (React)
```bash
cd frontend
npm install
npm start
```
Opens at http://localhost:3000 — demo login: ID `001` / password `test`
