// Banco SQLite (node:sqlite, já vem no Node 22) e criação das tabelas
const { DatabaseSync } = require('node:sqlite');
const path = require('path');
const db = new DatabaseSync(path.join(__dirname, 'oscar.db'));
db.exec('PRAGMA foreign_keys = ON;');
function criarTabelas() {
  db.exec(`
    CREATE TABLE IF NOT EXISTS usuario (
      id         INTEGER PRIMARY KEY AUTOINCREMENT,
      login      TEXT    NOT NULL UNIQUE,
      senha_hash TEXT    NOT NULL,
      nome       TEXT    NOT NULL
    );
    CREATE INDEX IF NOT EXISTS idx_usuario_login ON usuario(login);
    -- cada login gera uma sessão com token
    CREATE TABLE IF NOT EXISTS sessao (
      id         INTEGER PRIMARY KEY AUTOINCREMENT,
      usuario_id INTEGER NOT NULL REFERENCES usuario(id),
      token      INTEGER NOT NULL CHECK (token BETWEEN 0 AND 100),
      criado_em  TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
      ativa      INTEGER NOT NULL DEFAULT 1 CHECK (ativa IN (0,1))
    );
    CREATE INDEX IF NOT EXISTS idx_sessao_usuario ON sessao(usuario_id);
    -- filmes e diretores vêm dos JSONs da Academia
    CREATE TABLE IF NOT EXISTS filme (
      id     INTEGER PRIMARY KEY,
      nome   TEXT NOT NULL,
      genero TEXT NOT NULL,
      foto   TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS diretor (
      id   INTEGER PRIMARY KEY,
      nome TEXT NOT NULL
    );
    -- usuario_id UNIQUE: 1 voto por usuário
    CREATE TABLE IF NOT EXISTS voto (
      id         INTEGER PRIMARY KEY AUTOINCREMENT,
      usuario_id INTEGER NOT NULL UNIQUE REFERENCES usuario(id),
      filme_id   INTEGER NOT NULL REFERENCES filme(id),
      diretor_id INTEGER NOT NULL REFERENCES diretor(id),
      sessao_id  INTEGER NOT NULL REFERENCES sessao(id),
      data       TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
    );
  `);
}
module.exports = { db, criarTabelas };
