// =====================================================================================
//  Projeto Fase 2 - Banco de Dados NoSQL (MongoDB)
//  Script de criacao do banco 'apostas_esportivas': colecoes, validacoes ($jsonSchema),
//  indices, contadores de chave e carga inicial (mesmos dados do backup da Fase 1).
//
//  Execucao:  mongosh --file scripts/criar_banco_mongodb.js
//  ATENCAO:   o script APAGA e recria o banco 'apostas_esportivas'.
// =====================================================================================

const banco = db.getSiblingDB("apostas_esportivas");
banco.dropDatabase();

// ---------- Funcoes auxiliares ----------
const int = (n) => NumberInt(n);
const dec = (v) => NumberDecimal(v);
// Data/hora no fuso local da maquina (mesma conversao usada pelo Spring para LocalDateTime/LocalDate)
const data = (texto) => new Date(texto.replace(" ", "T"));

// Valores permitidos (equivalentes as CHECK constraints da Fase 1)
const STATUS_APOSTA = ["PENDENTE", "GANHA", "PERDIDA", "CANCELADA"];
const STATUS_USUARIO = ["ATIVO", "BLOQUEADO", "INATIVO"];
const STATUS_EVENTO = ["AGENDADO", "AO_VIVO", "FINALIZADO", "CANCELADO"];
const STATUS_MERCADO = ["ABERTO", "SUSPENSO", "FECHADO"];
const TIPO_COMPETIDOR = ["TIME", "INDIVIDUAL"];

// =====================================================================================
//  1. CRIACAO DAS COLECOES COM VALIDACAO DE ESQUEMA
// =====================================================================================

banco.createCollection("usuario", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "nome", "email", "senha", "dataCadastro", "status"],
    properties: {
      _id:          { bsonType: "int" },
      nome:         { bsonType: "string", maxLength: 150 },
      email:        { bsonType: "string", maxLength: 150 },
      senha:        { bsonType: "string", maxLength: 255 },
      dataCadastro: { bsonType: "date" },
      status:       { enum: STATUS_USUARIO }
    }
  } }
});

banco.createCollection("esporte", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "nome", "maxCompetidoresEvento"],
    properties: {
      _id:                   { bsonType: "int" },
      nome:                  { bsonType: "string", maxLength: 100 },
      maxCompetidoresEvento: { bsonType: "int", minimum: 2 }
    }
  } }
});

banco.createCollection("competicao", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "nome", "dataInicio", "esporte"],
    properties: {
      _id:        { bsonType: "int" },
      nome:       { bsonType: "string", maxLength: 150 },
      pais:       { bsonType: "string", maxLength: 60 },
      dataInicio: { bsonType: "date" },
      dataFim:    { bsonType: "date" },
      esporte:    { bsonType: "int", description: "referencia para esporte._id" }
    }
  } }
});

banco.createCollection("competidor", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "nome", "tipo"],
    properties: {
      _id:  { bsonType: "int" },
      nome: { bsonType: "string", maxLength: 150 },
      tipo: { enum: TIPO_COMPETIDOR }
    }
  } }
});

banco.createCollection("evento_esportivo", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "dataHora", "status", "competicao"],
    properties: {
      _id:          { bsonType: "int" },
      descricao:    { bsonType: "string", maxLength: 200 },
      dataHora:     { bsonType: "date" },
      status:       { enum: STATUS_EVENTO },
      competicao:   { bsonType: "int", description: "referencia para competicao._id" },
      competidores: {
        bsonType: "array",
        uniqueItems: true,
        items: { bsonType: "int" },
        description: "participacao N:N embutida: lista de competidor._id"
      }
    }
  } }
});

banco.createCollection("mercado", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "tipo", "status", "evento"],
    properties: {
      _id:    { bsonType: "int" },
      tipo:   { bsonType: "string", maxLength: 50 },
      status: { enum: STATUS_MERCADO },
      evento: { bsonType: "int", description: "referencia para evento_esportivo._id" }
    }
  } }
});

banco.createCollection("opcao_aposta", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "resultado", "odd", "mercado"],
    properties: {
      _id:       { bsonType: "int" },
      resultado: { bsonType: "string", maxLength: 100 },
      odd:       { bsonType: "decimal" },
      descricao: { bsonType: "string", maxLength: 200 },
      mercado:   { bsonType: "int", description: "referencia para mercado._id" }
    }
  } }
});

banco.createCollection("aposta", {
  validator: { $jsonSchema: {
    bsonType: "object",
    required: ["_id", "status", "dataHora", "valor", "usuario", "itens"],
    properties: {
      _id:          { bsonType: "int" },
      status:       { enum: STATUS_APOSTA },
      dataHora:     { bsonType: "date" },
      valor:        { bsonType: "decimal" },
      valorRetorno: { bsonType: "decimal" },
      usuario:      { bsonType: "int", description: "referencia para usuario._id" },
      itens: {
        bsonType: "array",
        minItems: 1,
        description: "itens da aposta embutidos no bilhete",
        items: {
          bsonType: "object",
          required: ["coditem", "oddcadastrada", "resultado", "opcao"],
          properties: {
            coditem:       { bsonType: "int" },
            oddcadastrada: { bsonType: "decimal" },
            resultado:     { enum: STATUS_APOSTA },
            opcao:         { bsonType: "int", description: "referencia para opcao_aposta._id" }
          }
        }
      }
    }
  } }
});

// Colecao de contadores que substitui as SEQUENCES do PostgreSQL
banco.createCollection("contadores");

// =====================================================================================
//  2. INDICES (unicidade e consultas pelas referencias)
// =====================================================================================

banco.usuario.createIndex({ email: 1 }, { unique: true, name: "uk_usuario_email" });
banco.esporte.createIndex({ nome: 1 }, { unique: true, name: "uk_esporte_nome" });
banco.competicao.createIndex({ esporte: 1 }, { name: "idx_competicao_esporte" });
banco.evento_esportivo.createIndex({ competicao: 1 }, { name: "idx_evento_competicao" });
banco.evento_esportivo.createIndex({ competidores: 1 }, { name: "idx_evento_competidores" });
banco.mercado.createIndex({ evento: 1 }, { name: "idx_mercado_evento" });
banco.opcao_aposta.createIndex({ mercado: 1 }, { name: "idx_opcao_mercado" });
banco.aposta.createIndex({ usuario: 1 }, { name: "idx_aposta_usuario" });
banco.aposta.createIndex({ "itens.opcao": 1 }, { name: "idx_item_aposta_opcao" });

// =====================================================================================
//  3. CARGA INICIAL DE DADOS
// =====================================================================================

banco.usuario.insertMany([
  [1, "Carlos Silva", "carlos.silva@email.com", "$2b$10$hashfake1", "2026-08-01 10:00:00", "ATIVO"],
  [2, "Ana Beatriz Souza", "ana.souza@email.com", "$2b$10$hashfake2", "2026-08-05 11:30:00", "ATIVO"],
  [3, "Joao Pereira", "joao.pereira@email.com", "$2b$10$hashfake3", "2026-08-10 14:15:00", "ATIVO"],
  [4, "Mariana Costa", "mariana.costa@email.com", "$2b$10$hashfake4", "2026-08-12 16:45:00", "BLOQUEADO"],
  [5, "Pedro Almeida", "pedro.almeida@email.com", "$2b$10$hashfake5", "2026-08-15 09:20:00", "ATIVO"],
  [6, "Fernanda Lima", "fernanda.lima@email.com", "$2b$10$hashfake6", "2026-08-18 18:00:00", "ATIVO"],
  [7, "Rafael Santos", "rafael.santos@email.com", "$2b$10$hashfake7", "2026-08-20 20:10:00", "ATIVO"],
  [8, "Juliana Oliveira", "juliana.oliveira@email.com", "$2b$10$hashfake8", "2026-08-22 13:50:00", "INATIVO"],
  [9, "Bruno Ferreira", "bruno.ferreira@email.com", "$2b$10$hashfake9", "2026-08-25 15:30:00", "ATIVO"],
  [10, "Camila Rodrigues", "camila.rodrigues@email.com", "$2b$10$hashfake10", "2026-08-28 17:00:00", "ATIVO"],
  [11, "Lucas Martins", "lucas.martins@email.com", "$2b$10$hashfake11", "2026-09-01 10:00:00", "ATIVO"],
  [12, "Beatriz Carvalho", "beatriz.carvalho@email.com", "$2b$10$hashfake12", "2026-09-02 12:00:00", "BLOQUEADO"],
  [13, "Thiago Gomes", "thiago.gomes@email.com", "$2b$10$hashfake13", "2026-09-03 14:00:00", "ATIVO"],
  [14, "Larissa Ribeiro", "larissa.ribeiro@email.com", "$2b$10$hashfake14", "2026-09-04 15:30:00", "ATIVO"]
].map(([id, nome, email, senha, cadastro, status]) =>
  ({ _id: int(id), nome, email, senha, dataCadastro: data(cadastro), status })));

banco.esporte.insertMany([
  [1, "Futebol", 2],
  [2, "Basquete", 2],
  [3, "Tenis", 2],
  [4, "Volei", 2],
  [5, "MMA", 2],
  [6, "Formula 1", 20],
  [7, "CS:GO (Esports)", 2],
  [8, "Futebol Americano", 2],
  [9, "Rugby", 15]
].map(([id, nome, max]) => ({ _id: int(id), nome, maxCompetidoresEvento: int(max) })));

banco.competicao.insertMany([
  [1, "Brasileirao Serie A", null, "2026-04-10", "2026-12-06", 1],
  [2, "Champions League", null, "2026-09-15", "2027-05-29", 1],
  [3, "Copa do Brasil", null, "2026-02-20", "2026-10-25", 1],
  [4, "NBA Regular Season", null, "2026-10-20", "2027-04-15", 2],
  [5, "ATP Masters 1000", null, "2026-08-01", "2026-11-15", 3],
  [6, "Superliga de Volei", null, "2026-10-01", "2027-04-30", 4],
  [7, "UFC Fight Night", null, "2026-01-01", "2026-12-31", 5],
  [8, "Formula 1 - Temporada", null, "2026-03-01", "2026-11-30", 6],
  [9, "IEM CS:GO Major", null, "2026-10-10", "2026-10-28", 7],
  [10, "Copa do Mundo de Rugby 2026", "Franca", "2026-10-01", "2026-11-30", 9]
].map(([id, nome, pais, inicio, fim, esporte]) => {
  const doc = { _id: int(id), nome, dataInicio: data(inicio + " 00:00:00"), dataFim: data(fim + " 00:00:00"), esporte: int(esporte) };
  if (pais) doc.pais = pais;
  return doc;
}));

banco.competidor.insertMany([
  [1, "Flamengo", "TIME"], [2, "Palmeiras", "TIME"], [3, "Corinthians", "TIME"],
  [4, "Sao Paulo", "TIME"], [5, "Real Madrid", "TIME"], [6, "Manchester City", "TIME"],
  [7, "Bayern de Munique", "TIME"], [8, "PSG", "TIME"], [9, "Los Angeles Lakers", "TIME"],
  [10, "Boston Celtics", "TIME"], [11, "Golden State Warriors", "TIME"], [12, "Chicago Bulls", "TIME"],
  [13, "Carlos Alcaraz", "INDIVIDUAL"], [14, "Novak Djokovic", "INDIVIDUAL"], [15, "Jannik Sinner", "INDIVIDUAL"],
  [16, "Sada Cruzeiro", "TIME"], [17, "Minas Volei", "TIME"], [18, "Alex Poatan", "INDIVIDUAL"],
  [19, "Israel Adesanya", "INDIVIDUAL"], [20, "Islam Makhachev", "INDIVIDUAL"], [21, "Max Verstappen", "INDIVIDUAL"],
  [22, "Lewis Hamilton", "INDIVIDUAL"], [23, "Furia Esports", "TIME"], [24, "Natus Vincere", "TIME"],
  [26, "Gremio", "TIME"], [27, "Internacional", "TIME"], [28, "All Blacks", "TIME"],
  [29, "Springboks", "TIME"], [30, "Barcelona", "TIME"]
].map(([id, nome, tipo]) => ({ _id: int(id), nome, tipo })));

// A tabela associativa 'participacao' da Fase 1 virou o array embutido 'competidores'
banco.evento_esportivo.insertMany([
  [1, "2026-10-15 16:00:00", "AGENDADO", 1, "Rodada 26 - Flamengo x Palmeiras", [1, 2]],
  [2, "2026-09-13 18:30:00", "FINALIZADO", 1, "Rodada 25 - Corinthians x Sao Paulo", [3, 4]],
  [3, "2026-10-20 16:00:00", "AGENDADO", 2, "Fase de Grupos - Real Madrid x Manchester City", [5, 6]],
  [4, "2026-10-21 16:00:00", "AGENDADO", 2, "Fase de Grupos - PSG x Bayern de Munique", [8, 7]],
  [5, "2026-09-25 20:00:00", "FINALIZADO", 3, "Oitavas de Final - Gremio x Internacional", [26, 27]],
  [6, "2026-11-05 21:00:00", "AGENDADO", 4, "Temporada Regular - Lakers x Celtics", [9, 10]],
  [7, "2026-09-10 21:00:00", "FINALIZADO", 4, "Temporada Regular - Warriors x Bulls", [11, 12]],
  [8, "2026-10-18 14:00:00", "AGENDADO", 5, "Final Masculina - Carlos Alcaraz x Novak Djokovic", [13, 14]],
  [9, "2026-09-14 23:00:00", "FINALIZADO", 7, "Card Principal - Alex Poatan x Israel Adesanya", [18, 19]],
  [10, "2026-11-08 14:00:00", "AGENDADO", 8, "Grand Prix de Sao Paulo (Interlagos)", [21, 22]],
  [11, "2026-10-28 17:00:00", "AGENDADO", 9, "Grande Final Major - Furia Esports x Natus Vincere", [23, 24]],
  [12, "2026-10-12 19:30:00", "AGENDADO", 6, "Semifinal - Sada Cruzeiro x Minas Volei", [16, 17]],
  [13, "2026-10-15 16:00:00", "AGENDADO", 10, "Fase de Grupos - All Blacks x Springboks", [28, 29]],
  [14, "2026-10-01 16:00:00", "AGENDADO", 2, "Real Madrid x Barca", []]
].map(([id, dataHora, status, competicao, descricao, competidores]) => ({
  _id: int(id), descricao, dataHora: data(dataHora), status,
  competicao: int(competicao), competidores: competidores.map(int)
})));

banco.mercado.insertMany([
  [1, "ABERTO", "Vencedor da Partida (1X2)", 1],
  [2, "ABERTO", "Total de Gols (Mais/Menos 2.5)", 1],
  [3, "ABERTO", "Ambas as Equipes Marcam", 1],
  [4, "FECHADO", "Vencedor da Partida (1X2)", 2],
  [5, "FECHADO", "Total de Gols (Mais/Menos 2.5)", 2],
  [6, "ABERTO", "Vencedor da Partida (1X2)", 3],
  [7, "ABERTO", "Total de Gols (Mais/Menos 2.5)", 3],
  [8, "ABERTO", "Vencedor da Partida", 6],
  [9, "ABERTO", "Total de Pontos (Mais/Menos 220.5)", 6],
  [10, "ABERTO", "Vencedor da Partida", 8],
  [11, "ABERTO", "Total de Sets (Mais/Menos 3.5)", 8],
  [12, "FECHADO", "Vencedor da Luta", 9],
  [13, "FECHADO", "Metodo da Vitoria (KO / Decisao)", 9],
  [14, "ABERTO", "Vencedor do GP de F1", 10],
  [15, "ABERTO", "Vencedor do Confronto (MD3)", 11],
  [16, "ABERTO", "Total de Mapas (Mais/Menos 2.5)", 11]
].map(([id, status, tipo, evento]) => ({ _id: int(id), tipo, status, evento: int(evento) })));

banco.opcao_aposta.insertMany([
  [1, "Flamengo Vence", "2.15", "Vitoria do Flamengo no tempo normal", 1],
  [2, "Empate", "3.30", "Empate no tempo normal", 1],
  [3, "Palmeiras Vence", "3.40", "Vitoria do Palmeiras no tempo normal", 1],
  [4, "Mais de 2.5 Gols", "1.85", "Partida com 3 ou mais gols marcados", 2],
  [5, "Menos de 2.5 Gols", "1.95", "Partida com 2 gols ou menos marcados", 2],
  [6, "Sim (Ambas Marcam)", "1.75", "Flamengo e Palmeiras marcam ao menos 1 gol", 3],
  [7, "Nao (Ambas Marcam)", "2.05", "Pelo menos uma equipe termina sem marcar", 3],
  [8, "Corinthians Vence", "2.60", "Vitoria do Corinthians", 4],
  [9, "Empate", "3.10", "Empate classico", 4],
  [10, "Sao Paulo Vence", "2.80", "Vitoria do Sao Paulo", 4],
  [11, "Mais de 2.5 Gols", "2.10", "Jogo com mais de 2 gols", 5],
  [12, "Menos de 2.5 Gols", "1.70", "Jogo com menos de 3 gols", 5],
  [13, "Real Madrid Vence", "2.20", "Vitoria do Real Madrid no Santiago Bernabeu", 6],
  [14, "Empate", "3.60", "Empate no jogo de ida", 6],
  [15, "Manchester City Vence", "3.10", "Vitoria do Manchester City", 6],
  [16, "Mais de 2.5 Gols", "1.65", "Partida ofensiva com 3 ou mais gols", 7],
  [17, "Menos de 2.5 Gols", "2.25", "Partida truncada com ate 2 gols", 7],
  [18, "Los Angeles Lakers Vence", "1.85", "Vitoria dos Lakers em casa", 8],
  [19, "Boston Celtics Vence", "1.95", "Vitoria dos Celtics fora de casa", 8],
  [20, "Mais de 220.5 Pontos", "1.90", "Placar combinado superior a 220 pontos", 9],
  [21, "Menos de 220.5 Pontos", "1.90", "Placar combinado ate 220 pontos", 9],
  [22, "Carlos Alcaraz Campeao", "1.75", "Vitoria de Carlos Alcaraz", 10],
  [23, "Novak Djokovic Campeao", "2.10", "Vitoria de Novak Djokovic", 10],
  [24, "Mais de 3.5 Sets", "1.80", "Jogo decidido em 4 ou 5 sets", 11],
  [25, "Menos de 3.5 Sets", "2.00", "Jogo decidido em sets diretos (3x0)", 11],
  [26, "Alex Poatan Vence", "1.70", "Vitoria de Alex Poatan", 12],
  [27, "Israel Adesanya Vence", "2.15", "Vitoria de Israel Adesanya", 12],
  [28, "Vitoria por Nocaute (KO/TKO)", "1.85", "Fim por nocaute em qualquer round", 13],
  [29, "Vitoria por Decisao dos Juizes", "3.20", "Luta ate o 5o round", 13],
  [30, "Max Verstappen Vencedor", "1.55", "Vitoria de Max Verstappen em Interlagos", 14],
  [31, "Lewis Hamilton Vencedor", "4.50", "Vitoria de Lewis Hamilton em Interlagos", 14],
  [32, "Furia Esports Vence", "2.25", "Vitoria brasileira no Major de CS", 15],
  [33, "Natus Vincere Vence", "1.65", "Vitoria da NaVi no Major de CS", 15],
  [34, "Mais de 2.5 Mapas", "1.90", "Confronto vai ao 3o mapa decisivo", 16],
  [35, "Menos de 2.5 Mapas", "1.90", "Vitoria por 2 a 0 em mapas", 16]
].map(([id, resultado, odd, descricao, mercado]) =>
  ({ _id: int(id), resultado, odd: dec(odd), descricao, mercado: int(mercado) })));

// A tabela 'item_aposta' da Fase 1 virou o array embutido 'itens' de cada aposta
const item = (coditem, odd, resultado, opcao) =>
  ({ coditem: int(coditem), oddcadastrada: dec(odd), resultado, opcao: int(opcao) });

banco.aposta.insertMany([
  [2, "PERDIDA", "2026-09-13 15:00:00", "50.00", "0.00", 2, [item(2, "2.60", "PERDIDA", 8)]],
  [3, "GANHA", "2026-09-13 16:45:00", "50.00", "238.00", 3, [item(3, "1.70", "GANHA", 26), item(4, "2.80", "GANHA", 10)]],
  [4, "PENDENTE", "2026-10-01 10:20:00", "150.00", null, 5, [item(5, "2.15", "PENDENTE", 1)]],
  [5, "PENDENTE", "2026-10-02 14:10:00", "80.00", null, 6, [item(6, "2.20", "PENDENTE", 13), item(7, "1.75", "PENDENTE", 22)]],
  [6, "PENDENTE", "2026-10-03 09:40:00", "200.00", null, 7, [item(8, "1.55", "PENDENTE", 30)]],
  [7, "PENDENTE", "2026-10-04 11:15:00", "100.00", null, 9, [item(9, "2.25", "PENDENTE", 32)]],
  [8, "CANCELADA", "2026-10-04 16:30:00", "60.00", "60.00", 10, [item(10, "1.85", "CANCELADA", 4)]],
  [9, "PENDENTE", "2026-10-05 18:00:00", "50.00", null, 11, [item(11, "1.85", "PENDENTE", 18), item(12, "1.65", "PENDENTE", 16)]],
  [10, "PERDIDA", "2026-09-20 12:00:00", "100.00", "0.00", 13, [item(13, "3.40", "PERDIDA", 3)]]
].map(([id, status, dataHora, valor, retorno, usuario, itens]) => {
  const doc = { _id: int(id), status, dataHora: data(dataHora), valor: dec(valor), usuario: int(usuario), itens };
  if (retorno !== null) doc.valorRetorno = dec(retorno);
  return doc;
}));

// =====================================================================================
//  4. CONTADORES (ultimo _id usado em cada colecao, como os valores das SEQUENCES)
// =====================================================================================

const maiorId = (colecao) => {
  const ultimo = banco.getCollection(colecao).find({}, { _id: 1 }).sort({ _id: -1 }).limit(1).toArray()[0];
  return ultimo ? ultimo._id : 0;
};
const maiorItem = banco.aposta.aggregate([
  { $unwind: "$itens" },
  { $group: { _id: null, max: { $max: "$itens.coditem" } } }
]).toArray()[0];

banco.contadores.insertMany([
  { _id: "usuario", seq: int(maiorId("usuario")) },
  { _id: "esporte", seq: int(maiorId("esporte")) },
  { _id: "competicao", seq: int(maiorId("competicao")) },
  { _id: "competidor", seq: int(maiorId("competidor")) },
  { _id: "evento_esportivo", seq: int(maiorId("evento_esportivo")) },
  { _id: "mercado", seq: int(maiorId("mercado")) },
  { _id: "opcao_aposta", seq: int(maiorId("opcao_aposta")) },
  { _id: "aposta", seq: int(maiorId("aposta")) },
  { _id: "item_aposta", seq: int(maiorItem ? maiorItem.max : 0) }
]);

// =====================================================================================
//  Resumo
// =====================================================================================
print("Banco 'apostas_esportivas' criado com sucesso:");
banco.getCollectionNames().sort().forEach((c) =>
  print("  - " + c + ": " + banco.getCollection(c).countDocuments() + " documento(s)"));
