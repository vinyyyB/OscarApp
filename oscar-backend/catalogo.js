// Copia filmes e diretores do servidor da Academia pro banco.
// Se ele estiver fora do ar usa os arquivos de data/
const fs = require('fs');
const path = require('path');
const { db } = require('./db');
const URL_FILMES = 'http://200.236.3.97/filme.json';
const URL_DIRETORES = 'http://200.236.3.97/diretor.json';
async function buscarJson(url, arquivoLocal) {
try {
const resp = await fetch(url, { signal: AbortSignal.timeout(5000) });
if (!resp.ok) throw new Error('HTTP ' + resp.status);
return await resp.json();
} catch (e) {
console.warn(`Não consegui baixar ${url} (${e.message}). Usando data/${arquivoLocal}.`);
return JSON.parse(fs.readFileSync(path.join(__dirname, 'data', arquivoLocal), 'utf8'));
}
}
async function sincronizarCatalogo() {
const filmes = await buscarJson(URL_FILMES, 'filme.json');
const diretores = await buscarJson(URL_DIRETORES, 'diretor.json');
const upFilme = db.prepare(`INSERT INTO filme (id, nome, genero, foto) VALUES (?, ?, ?, ?)
ON CONFLICT(id) DO UPDATE SET nome = excluded.nome, genero = excluded.genero, foto =
excluded.foto`);
const upDiretor = db.prepare(`INSERT INTO diretor (id, nome) VALUES (?, ?)
ON CONFLICT(id) DO UPDATE SET nome = excluded.nome`);
for (const f of filmes) upFilme.run(Number(f.id), f.nome, f.genero, f.foto);
for (const d of diretores) upDiretor.run(Number(d.id), d.nome);
return { filmes, diretores };
}
module.exports = { sincronizarCatalogo };