// Backend do Oscar App (API REST, porta 3000). Rodar com npm start
const express = require('express');
const fs = require('fs');
const path = require('path');
const bcrypt = require('bcryptjs');
const { db, criarTabelas } = require('./db');
const { sincronizarCatalogo } = require('./catalogo');

const app = express();
app.use(express.json());

criarTabelas();

// mostra cada requisição no terminal
app.use((req, res, next) => {
  console.log(new Date().toLocaleTimeString(), req.method, req.url);
  next();
});

const vazio = (v) => v === undefined || v === null || String(v).trim() === '';

// POST /api/login  { login, senha }
app.post('/api/login', (req, res) => {
  const { login, senha } = req.body || {};
  if (vazio(login) || vazio(senha)) {
    return res.status(400).json({ sucesso: false, mensagem: 'Login e senha são obrigatórios.' });
  }

  const usuario = db.prepare('SELECT * FROM usuario WHERE login = ?').get(String(login).trim());
  if (!usuario || !bcrypt.compareSync(String(senha), usuario.senha_hash)) {
    return res.status(401).json({ sucesso: false, mensagem: 'Login ou senha incorretos.' });
  }

  // token aleatório de 0 a 100, salvo na sessão do usuário
  const token = Math.floor(Math.random() * 101);
  db.prepare('UPDATE sessao SET ativa = 0 WHERE usuario_id = ?').run(usuario.id);
  db.prepare('INSERT INTO sessao (usuario_id, token, ativa) VALUES (?, ?, 1)').run(usuario.id, token);

  const voto = db.prepare(`
      SELECT f.id AS filmeId, f.nome AS filmeNome, f.genero AS filmeGenero, f.foto AS filmeFoto,
             d.id AS diretorId, d.nome AS diretorNome
      FROM voto v
      JOIN filme f   ON f.id = v.filme_id
      JOIN diretor d ON d.id = v.diretor_id
      WHERE v.usuario_id = ?`).get(usuario.id);

  res.json({
    sucesso: true,
    mensagem: 'Login realizado com sucesso.',
    usuario: { id: usuario.id, nome: usuario.nome, login: usuario.login },
    token,
    votou: !!voto,
    voto: voto ? {
      filme: { id: String(voto.filmeId), nome: voto.filmeNome, genero: voto.filmeGenero, foto: voto.filmeFoto },
      diretor: { id: String(voto.diretorId), nome: voto.diretorNome },
    } : null,
  });
});

// POST /api/votos  { usuarioId, token, filme, diretor }
app.post('/api/votos', async (req, res) => {
  const { usuarioId, token, filme, diretor } = req.body || {};
  if (vazio(usuarioId) || vazio(token) || !filme || vazio(filme.id) || !diretor || vazio(diretor.id)) {
    return res.status(400).json({ sucesso: false, mensagem: 'Informe usuário, token, filme e diretor.' });
  }

  const tokenNum = Number(token);
  if (!Number.isInteger(tokenNum) || tokenNum < 0 || tokenNum > 100) {
    return res.status(400).json({ sucesso: false, mensagem: 'O token deve ser um número de 0 a 100.' });
  }

  // token tem que ser o da sessão ativa
  const sessao = db.prepare('SELECT * FROM sessao WHERE usuario_id = ? AND ativa = 1').get(Number(usuarioId));
  if (!sessao || sessao.token !== tokenNum) {
    return res.status(401).json({ sucesso: false, mensagem: 'Token inválido.' });
  }

  // só 1 voto por usuário
  const jaVotou = db.prepare('SELECT id FROM voto WHERE usuario_id = ?').get(Number(usuarioId));
  if (jaVotou) {
    return res.status(409).json({ sucesso: false, mensagem: 'Este usuário já votou.' });
  }

  // garante que filme e diretor estão no banco
  try { await sincronizarCatalogo(); } catch (e) { /* segue com o que já tem */ }
  db.prepare('INSERT OR IGNORE INTO filme (id, nome, genero, foto) VALUES (?, ?, ?, ?)')
    .run(Number(filme.id), String(filme.nome || ''), String(filme.genero || ''), String(filme.foto || ''));
  db.prepare('INSERT OR IGNORE INTO diretor (id, nome) VALUES (?, ?)')
    .run(Number(diretor.id), String(diretor.nome || ''));

  // grava o voto
  try {
    db.prepare('INSERT INTO voto (usuario_id, filme_id, diretor_id, sessao_id) VALUES (?, ?, ?, ?)')
      .run(Number(usuarioId), Number(filme.id), Number(diretor.id), sessao.id);
  } catch (e) {
    // UNIQUE(usuario_id) também barra voto repetido
    return res.status(409).json({ sucesso: false, mensagem: 'Este usuário já votou.' });
  }

  res.json({ sucesso: true, mensagem: 'Voto registrado com sucesso!' });
});

// cópia local dos JSONs (pra testar com outras listas)
app.get(['/api/filmes', '/filme.json'], (req, res) => res.sendFile(path.join(__dirname, 'data', 'filme.json')));
app.get(['/api/diretores', '/diretor.json'], (req, res) => res.sendFile(path.join(__dirname, 'data', 'diretor.json')));

// rota inexistente
app.use((req, res) => res.status(404).json({ sucesso: false, mensagem: 'Rota não encontrada.' }));

const PORTA = 3000;
app.listen(PORTA, '0.0.0.0', async () => {
  try { await sincronizarCatalogo(); } catch (e) { console.warn(e.message); }
  console.log(`Sistema Central rodando em http://localhost:${PORTA}`);
  console.log('No emulador Android use http://10.0.2.2:3000/');
});
