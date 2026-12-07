// Recria o banco com os usuários de teste (npm run seed)
const fs = require('fs');
const path = require('path');
const bcrypt = require('bcryptjs');
const arquivo = path.join(__dirname, 'oscar.db');
if (fs.existsSync(arquivo)) fs.unlinkSync(arquivo);
const { db, criarTabelas } = require('./db');
const { sincronizarCatalogo } = require('./catalogo');
(async () => {
criarTabelas();
const { filmes, diretores } = await sincronizarCatalogo();
const usuarios = [
  // login, senha, nome
  ['ana',     '1234', 'Ana Souza'],      // nunca usado
  ['bruno',   '1234', 'Bruno Lima'],     // nunca usado
  ['carla',   '1234', 'Carla Mendes'],   // já logou, não votou
  ['diego',   '1234', 'Diego Rocha'],    // já logou, não votou
  ['eduarda', '1234', 'Eduarda Alves'],  // já votou
];
const insUser = db.prepare('INSERT INTO usuario (login, senha_hash, nome) VALUES (?, ?, ?)');
for (const [login, senha, nome] of usuarios) insUser.run(login, bcrypt.hashSync(senha, 10),
nome);
const id = (login) => db.prepare('SELECT id FROM usuario WHERE login = ?').get(login).id;
const insSessao = db.prepare('INSERT INTO sessao (usuario_id, token, ativa) VALUES (?, ?, 0)');
insSessao.run(id('carla'), 42);
insSessao.run(id('diego'), 7);
const sessaoEduarda = insSessao.run(id('eduarda'), 88).lastInsertRowid;
db.prepare('INSERT INTO voto (usuario_id, filme_id, diretor_id, sessao_id) VALUES (?, ?, ?, ?)')
.run(id('eduarda'), Number(filmes[0].id), Number(diretores[0].id), sessaoEduarda);
console.log('Banco criado em oscar.db');
console.table(db.prepare(`SELECT u.login, u.nome,
(SELECT COUNT(*) FROM sessao s WHERE s.usuario_id = u.id) AS logins,
CASE WHEN v.id IS NULL THEN 'não' ELSE 'sim' END AS votou
FROM usuario u LEFT JOIN voto v ON v.usuario_id = u.id`).all());
console.log(`${filmes.length} filmes e ${diretores.length} diretores sincronizados.`);
})();