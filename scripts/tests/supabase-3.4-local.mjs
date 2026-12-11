/** Somente PostgreSQL WASM em memoria. Nunca recebe URL/credenciais de servidor.
 * auth.uid/jwt abaixo sao stubs locais, NAO validam JWTs Supabase.
 * node scripts/tests/supabase-3.4-local.mjs /tmp/ampara-sql34/node_modules/@electric-sql/pglite/dist/index.js
 */
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
const { PGlite } = await import(process.argv[2] ?? '@electric-sql/pglite');
const pg = new PGlite();
const root = new URL('../../', import.meta.url);
const read = name => readFileSync(new URL(name, root), 'utf8');
const proposta = read('docs/AMPARA_SUPABASE_SEGURANCA_02_PROPOSTA.sql');
const complementar = read('docs/resultado-verificacao-complementar.md');
const originais = read('docs/resultados-verificacao-supabase.md');
const extrair = (texto, nome) => {
  const linha = texto.split('\n').find(l => l.includes(`CREATE OR REPLACE FUNCTION ${nome}(`));
  assert.ok(linha, `Definicao registrada ausente: ${nome}`);
  return linha.slice(linha.indexOf('CREATE OR REPLACE FUNCTION')).split('|')[0].trim().replaceAll('<br>', '\n');
};
let testes = 0;
async function caso(nome, executar) { await executar(); testes++; console.log(`OK ${nome}`); }
const a='00000000-0000-4000-8000-000000000001';
const b='00000000-0000-4000-8000-000000000002';
const c='00000000-0000-4000-8000-000000000003';
const d='00000000-0000-4000-8000-000000000004';
async function cliente(id, anonima, sql, params=[], papel='authenticated') {
  await pg.exec(`SET ROLE ${papel}`);
  try {
    await pg.query("SELECT set_config('request.jwt.claims',$1,false)",[JSON.stringify({sub:id,role:papel,is_anonymous:anonima})]);
    assert.equal((await pg.query('SELECT current_user AS papel')).rows[0].papel,papel);
    return await pg.query(sql,params);
  } finally { await pg.exec('RESET ROLE'); }
}
async function proibido(id,anonima,sql,params=[],papel='authenticated') {
  let codigo;
  try { await cliente(id,anonima,sql,params,papel); } catch(e) {codigo=e.code;}
  assert.equal(codigo,'42501','Esperava negacao real por privilegio/RLS no motor PostgreSQL local');
}
try {
await pg.exec(`
CREATE ROLE anon; CREATE ROLE authenticated;
CREATE SCHEMA auth; CREATE SCHEMA private;
GRANT USAGE ON SCHEMA public,auth,private TO anon,authenticated;
CREATE FUNCTION auth.jwt() RETURNS jsonb LANGUAGE sql STABLE AS $$ SELECT coalesce(nullif(current_setting('request.jwt.claims',true),''),'{}')::jsonb $$;
CREATE FUNCTION auth.uid() RETURNS uuid LANGUAGE sql STABLE AS $$ SELECT (auth.jwt()->>'sub')::uuid $$;
CREATE TABLE auth.users(id uuid PRIMARY KEY,is_anonymous boolean NOT NULL DEFAULT true);
INSERT INTO auth.users(id) VALUES ('${a}'),('${b}'),('${c}'),('${d}');
CREATE TABLE public.usuarios(id uuid PRIMARY KEY REFERENCES auth.users(id),id_local uuid UNIQUE,papel text NOT NULL DEFAULT 'assistido',nome text NOT NULL,
 sobrenome text DEFAULT '',data_nascimento date,telefone text,perfil_acessibilidade text DEFAULT 'padrao',tamanho_fonte text DEFAULT 'medio',
 alto_contraste boolean DEFAULT false,modo_escuro boolean DEFAULT false,biometria_habilitada boolean DEFAULT false,modo_assistido_ativo boolean DEFAULT false,
 onboarding_concluido boolean DEFAULT false,criado_em timestamptz DEFAULT now(),atualizado_em timestamptz DEFAULT now(),excluido_em timestamptz);
CREATE TABLE public.lembretes(id uuid PRIMARY KEY,usuario_id uuid,tipo text);
CREATE TABLE public.checkins_lembrete(id uuid PRIMARY KEY,usuario_id uuid,lembrete_id uuid,status text);
CREATE TABLE public.configuracoes_saudacao(id uuid PRIMARY KEY,usuario_id uuid);
CREATE TABLE public.consentimentos(id uuid PRIMARY KEY,usuario_id uuid,tipo text,aceito boolean,revogado_em timestamptz);
CREATE TABLE public.conversas_ara(id uuid PRIMARY KEY,usuario_id uuid);
CREATE TABLE public.rede_apoio(id uuid PRIMARY KEY,usuario_id uuid,cuidador_id uuid,nivel_permissao text,status text,removido_em timestamptz);
CREATE TABLE public.tokens_pareamento(id uuid PRIMARY KEY,gerado_por uuid);
CREATE TABLE public.notificacoes_seguranca(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,usuario_id uuid,cuidador_principal_id uuid,tipo_evento text,membro_afetado_id uuid,lida boolean DEFAULT false);
INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES
 ('${a}','${a}','Ficticio A','assistido',true),('${b}','${b}','Ficticio B','assistido',true),('${c}','${c}','Ficticio C','cuidador',true);
INSERT INTO public.lembretes VALUES ('${a}','${a}','medicamento'),('${b}','${b}','compromisso');
INSERT INTO public.rede_apoio VALUES ('${a}','${a}','${c}','cuidador_principal','ativo',NULL);
`);
for(const nome of ['private.notificar_checkin','private.notificar_mudanca_rede','private.tem_visao_agenda','private.bloquear_troca_id_local'])
  await pg.exec(extrair(complementar,nome));
await pg.exec(extrair(originais,'public.remover_vinculo_apoio'));
for(const [nome,arg] of [['gerar_token_pareamento','uuid'],['consumir_token_pareamento','text'],['definir_cuidador_principal','uuid'],['listar_pessoas_apoiadas','']]) {
  await pg.exec(`CREATE FUNCTION public.${nome}(${arg}) RETURNS boolean LANGUAGE sql SECURITY DEFINER SET search_path='' AS $$ SELECT false $$;
  REVOKE EXECUTE ON FUNCTION public.${nome}(${arg}) FROM PUBLIC,anon,authenticated;`);
}
await pg.exec(`REVOKE EXECUTE ON FUNCTION public.remover_vinculo_apoio(uuid) FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.remover_vinculo_apoio(uuid) TO authenticated;
CREATE TRIGGER notificar AFTER INSERT OR UPDATE ON public.checkins_lembrete FOR EACH ROW EXECUTE FUNCTION private.notificar_checkin();
CREATE TRIGGER rede AFTER INSERT OR UPDATE ON public.rede_apoio FOR EACH ROW EXECUTE FUNCTION private.notificar_mudanca_rede();
CREATE TRIGGER trg_bloquear_troca_id_local BEFORE UPDATE OF id_local ON public.usuarios FOR EACH ROW EXECUTE FUNCTION private.bloquear_troca_id_local();
CREATE PUBLICATION ampara_teste_publicacao FOR TABLE public.notificacoes_seguranca,public.lembretes,public.usuarios;
`);
const tabelas=['usuarios','lembretes','checkins_lembrete','configuracoes_saudacao','consentimentos','conversas_ara','notificacoes_seguranca','rede_apoio','tokens_pareamento'];
const sensiveis=tabelas.filter(t=>t!=='usuarios');
for(const t of tabelas) await pg.exec(`ALTER TABLE public.${t} ENABLE ROW LEVEL SECURITY;`);
await pg.exec(`GRANT SELECT,INSERT ON public.usuarios TO authenticated;
GRANT UPDATE(id_local,nome,sobrenome) ON public.usuarios TO authenticated;
CREATE POLICY usuarios_select_proprio ON public.usuarios FOR SELECT TO authenticated USING (auth.uid()=id);
CREATE POLICY usuarios_insert_proprio ON public.usuarios FOR INSERT TO authenticated WITH CHECK (auth.uid()=id);
CREATE POLICY usuarios_update_proprio ON public.usuarios FOR UPDATE TO authenticated USING (auth.uid()=id) WITH CHECK (auth.uid()=id);
GRANT SELECT ON public.notificacoes_seguranca,public.rede_apoio,public.tokens_pareamento TO authenticated;
GRANT UPDATE(lida) ON public.notificacoes_seguranca TO authenticated;
CREATE POLICY notificacoes_destinatario_select ON public.notificacoes_seguranca FOR SELECT TO authenticated USING (auth.uid()=cuidador_principal_id);
CREATE POLICY notificacoes_destinatario_update ON public.notificacoes_seguranca FOR UPDATE TO authenticated USING (auth.uid()=cuidador_principal_id) WITH CHECK (auth.uid()=cuidador_principal_id);
CREATE POLICY rede ON public.rede_apoio FOR SELECT TO authenticated USING (auth.uid() IN (usuario_id,cuidador_id));
CREATE POLICY tokens ON public.tokens_pareamento FOR SELECT TO authenticated USING (auth.uid()=gerado_por);`);
for(const t of ['lembretes','checkins_lembrete','configuracoes_saudacao','consentimentos','conversas_ara'])
 await pg.exec(`GRANT SELECT,INSERT,UPDATE,DELETE ON public.${t} TO authenticated;
 CREATE POLICY dono ON public.${t} FOR ALL TO authenticated USING (auth.uid()=usuario_id) WITH CHECK (auth.uid()=usuario_id);`);
for(const t of ['lembretes','checkins_lembrete']) await pg.exec(`CREATE POLICY cuidador ON public.${t} FOR SELECT TO authenticated USING (private.tem_visao_agenda(usuario_id));`);
await caso('reproducao-local-divergencia-notificacao-sem-consentimento',async()=>{
 await pg.exec(`INSERT INTO public.checkins_lembrete VALUES ('${a}','${a}','${a}','concluido')`);
 assert.equal((await cliente(c,true,'SELECT id FROM public.notificacoes_seguranca')).rows.length,1);
 assert.equal((await cliente(c,false,'SELECT id FROM public.lembretes')).rows.length,0);
});
const historicoAntes=(await pg.query('SELECT * FROM public.notificacoes_seguranca ORDER BY id')).rows;
const checkinsAntes=(await pg.query('SELECT * FROM public.checkins_lembrete ORDER BY id')).rows;
await caso('aplicacao-e-reaplicacao-sql-exato',async()=>{await pg.exec(proposta);await pg.exec(proposta);});
await caso('inspecao-read-only-compila-e-executa',async()=>{await pg.exec(read('docs/inspecao-supabase-3.4.sql'));});
await caso('historicos-e-checkins-preservados',async()=>{
 assert.deepEqual((await pg.query('SELECT * FROM public.notificacoes_seguranca ORDER BY id')).rows,historicoAntes);
 assert.deepEqual((await pg.query('SELECT * FROM public.checkins_lembrete ORDER BY id')).rows,checkinsAntes);
});
await caso('perfil-minimo-anonimo-e-permanente-proprio-versus-terceiro',async()=>{
 for(const anonima of [true,false]) {
  assert.equal((await cliente(a,anonima,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[a])).rows.length,1);
  assert.equal((await cliente(a,anonima,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[b])).rows.length,0);
  await proibido(a,anonima,'SELECT nome FROM public.usuarios WHERE id=$1',[a]);
 }
});
await caso('insert-minimo-proprio-sem-trocar-uuid-ou-papel',async()=>{
 await cliente(d,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,true)',[d,'Ficticio D','assistido']);
 await proibido(d,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,true)',[b,'Ficticio','cuidador']);
 await proibido(d,true,'UPDATE public.usuarios SET papel=$1 WHERE id=$2',['cuidador',d]);
 await proibido(d,true,'UPDATE public.usuarios SET id_local=$1 WHERE id=$2',[b,d]);
});
await caso('oito-tabelas-negam-anonimo-permanente-proprio-e-terceiro',async()=>{
 for(const t of sensiveis) for(const id of [a,b,c]) for(const anonima of [true,false]) await proibido(id,anonima,`SELECT * FROM public.${t}`);
 await proibido(a,true,'SELECT id,id_local FROM public.usuarios',[],'anon');
});
await caso('consentimento-vinculo-ativo-inativo-revogado-nao-furam-quarentena',async()=>{
 for(const estado of ['sem_vinculo','inativo','sem_consentimento','consentido','revogado']) {
  await pg.exec(`UPDATE public.rede_apoio SET status='${estado==='inativo'?'removido':'ativo'}'; DELETE FROM public.consentimentos;`);
  if(['consentido','revogado'].includes(estado)) await pg.query('INSERT INTO public.consentimentos VALUES ($1,$2,$3,true,$4)',[a,a,'compartilhamento_cuidador',estado==='revogado'?'2026-10-17T00:00:00Z':null]);
  const id=estado==='sem_vinculo'?b:c;
  for(const anonima of [true,false]) { await proibido(id,anonima,'SELECT id FROM public.notificacoes_seguranca');await proibido(id,anonima,'SELECT id FROM public.lembretes'); }
 }
});
await caso('produtores-de-checkin-e-rede-suspensos-inclusive-administrativo',async()=>{
 await pg.exec(`INSERT INTO public.checkins_lembrete VALUES ('${b}','${b}','${b}','atrasado');
 UPDATE public.rede_apoio SET status='removido'; UPDATE public.rede_apoio SET status='ativo';`);
 assert.deepEqual((await pg.query('SELECT * FROM public.notificacoes_seguranca ORDER BY id')).rows,historicoAntes);
});
await caso('publicacoes-sem-as-nove-tabelas',async()=>{
 assert.equal((await pg.query("SELECT * FROM pg_catalog.pg_publication_tables WHERE pubname='ampara_teste_publicacao'")).rows.length,0);
});
await caso('quatro-rpcs-continuam-bloqueadas',async()=>{
 for(const sql of [`SELECT public.gerar_token_pareamento('${a}')`,`SELECT public.consumir_token_pareamento('fixture')`,
  `SELECT public.definir_cuidador_principal('${a}')`,'SELECT public.listar_pessoas_apoiadas()']) await proibido(c,false,sql);
});
await caso('cancelamento-preservado-so-participante-incluindo-anonimo',async()=>{
 assert.equal((await cliente(b,false,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,false);
 assert.equal((await cliente(a,true,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,true);
 assert.equal((await cliente(c,false,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,false);
});
await caso('politica-restritiva-nega-mesmo-com-grant-acidental',async()=>{
 for(const t of sensiveis) {
  await pg.exec(`GRANT SELECT,INSERT,UPDATE,DELETE ON public.${t} TO authenticated`);
  assert.equal((await cliente(a,false,`SELECT * FROM public.${t}`)).rows.length,0);
 }
 await proibido(a,false,'INSERT INTO public.lembretes VALUES ($1,$2,$3)',[d,a,'medicamento']);
 assert.equal((await cliente(a,false,'UPDATE public.lembretes SET tipo=$1 RETURNING id',['compromisso'])).rows.length,0);
 assert.equal((await cliente(a,false,'DELETE FROM public.lembretes RETURNING id')).rows.length,0);
 await pg.exec(proposta);
});
await caso('precondicoes-abortam-views-rpcs-e-publicacoes-globais',async()=>{
 const cenarios=[
  ["CREATE VIEW public.fixture_view AS SELECT id FROM public.lembretes","DROP VIEW public.fixture_view"],
  ["GRANT EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) TO authenticated","REVOKE EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) FROM authenticated"],
  ["CREATE PUBLICATION fixture_global FOR ALL TABLES","DROP PUBLICATION fixture_global"]
 ];
 for(const [criar,desfazer] of cenarios) {
  await pg.exec(criar);let codigo;
  try {await pg.exec(proposta);} catch(e){codigo=e.code;await pg.exec('ROLLBACK');}
  assert.equal(codigo,'P0001');await pg.exec(desfazer);await pg.exec(proposta);
 }
});
await caso('heranca-de-grants-faz-poscondicao-reverter-transacao',async()=>{
 await pg.exec('CREATE ROLE fixture_leitor; GRANT SELECT ON public.usuarios TO fixture_leitor; GRANT fixture_leitor TO authenticated');
 let codigo;
 try {await pg.exec(proposta);}catch(e){codigo=e.code;await pg.exec('ROLLBACK');}
 assert.equal(codigo,'P0001');
 await pg.exec('REVOKE fixture_leitor FROM authenticated; REVOKE SELECT ON public.usuarios FROM fixture_leitor; DROP ROLE fixture_leitor');
 await pg.exec(proposta);
});
console.log('Motor local: '+(await pg.query('SELECT version() AS v')).rows[0].v.split(' on ')[0]);
console.log(`VALIDADO LOCALMENTE: ${testes} grupos; PostgreSQL WASM, claims simuladas; zero chamadas Supabase.`);
} catch(e) {
 console.error(`FALHA LOCAL: ${e.name}; codigo=${e.code ?? 'assert'}; ${e.code ? 'ver SQL/fixture local' : e.message}`);
 process.exitCode=1;
} finally { await pg.close(); }
