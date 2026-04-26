// Mirrors data/ files from the Java project
// users.txt: 001|test|8a860864  and  676767|Bothkdortouch|c5b165ef
// products_001.txt: f-01|apple|fruit|10.0|20

export const SEED_USERS = [
  { id: '001',    username: 'test',           passwordHash: '8a860864' },
  { id: '676767', username: 'Bothkdortouch',  passwordHash: 'c5b165ef' },
];

export const SEED_INVENTORIES = {
  '001': [
    { productId: 'f-01', name: 'Apple', category: 'Fruit', price: 10.0, quantity: 20 },
  ],
  '676767': [],
};

export const SEED_HISTORIES = {
  '001':    ['ADD: f-01 - Apple'],
  '676767': [],
};
