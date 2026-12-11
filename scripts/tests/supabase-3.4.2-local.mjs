/** Somente PostgreSQL WASM em memoria. Nunca recebe URL/credenciais de servidor.
 * auth.uid/jwt abaixo sao stubs locais, NAO validam JWTs Supabase.
 * node scripts/tests/supabase-3.4.2-local.mjs /tmp/ampara-sql34/node_modules/@electric-sql/pglite/dist/index.js
 */
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
const { PGlite } = await import(process.argv[2] ?? '@electric-sql/pglite');
const pg = new PGlite();
const root = new URL('../../', import.meta.url);
const read = name => readFileSync(new URL(name, root), 'utf8');
const proposta = read('docs/AMPARA_SUPABASE_SEGURANCA_02_REVISADO.sql');
const propostaOriginal = read('docs/AMPARA_SUPABASE_SEGURANCA_02_PROPOSTA.sql');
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
CREATE ROLE anon; CREATE ROLE authenticated; CREATE ROLE service_role BYPASSRLS; CREATE ROLE authenticator; GRANT anon,authenticated TO authenticator;
CREATE SCHEMA auth; CREATE SCHEMA private;
GRANT USAGE ON SCHEMA public,auth TO anon,authenticated; GRANT USAGE ON SCHEMA private TO authenticated;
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
for(const nome of ['private.notificar_checkin','private.notificar_mudanca_rede','private.tem_visao_agenda','private.bloquear_troca_id_local','private.atualizar_timestamp'])
  await pg.exec(extrair(complementar,nome));
await pg.exec(extrair(originais,'public.remover_vinculo_apoio'));
for(const [nome,arg] of [['gerar_token_pareamento','uuid'],['consumir_token_pareamento','text'],['definir_cuidador_principal','uuid'],['listar_pessoas_apoiadas','']]) {
  await pg.exec(`CREATE FUNCTION public.${nome}(${arg}) RETURNS boolean LANGUAGE sql SECURITY DEFINER SET search_path='' AS $$ SELECT false $$;
  REVOKE EXECUTE ON FUNCTION public.${nome}(${arg}) FROM PUBLIC,anon,authenticated;`);
}
await pg.exec(`REVOKE EXECUTE ON FUNCTION public.remover_vinculo_apoio(uuid) FROM PUBLIC,anon;
GRANT EXECUTE ON FUNCTION public.remover_vinculo_apoio(uuid) TO authenticated;
REVOKE EXECUTE ON FUNCTION private.notificar_checkin(),private.notificar_mudanca_rede(),
 private.tem_visao_agenda(uuid),private.bloquear_troca_id_local(),private.atualizar_timestamp() FROM PUBLIC,anon,authenticated;
GRANT EXECUTE ON FUNCTION private.tem_visao_agenda(uuid) TO authenticated;
CREATE TRIGGER trg_notif_checkins AFTER INSERT OR UPDATE OF status ON public.checkins_lembrete FOR EACH ROW EXECUTE FUNCTION private.notificar_checkin();
CREATE TRIGGER trg_notif_rede AFTER INSERT OR UPDATE ON public.rede_apoio FOR EACH ROW EXECUTE FUNCTION private.notificar_mudanca_rede();
CREATE TRIGGER trg_bloquear_troca_id_local BEFORE UPDATE OF id_local ON public.usuarios FOR EACH ROW EXECUTE FUNCTION private.bloquear_troca_id_local();
CREATE TRIGGER trg_config_saudacao_atualizado_em BEFORE UPDATE ON public.configuracoes_saudacao FOR EACH ROW EXECUTE FUNCTION private.atualizar_timestamp();
CREATE TRIGGER trg_lembretes_atualizado_em BEFORE UPDATE ON public.lembretes FOR EACH ROW EXECUTE FUNCTION private.atualizar_timestamp();
CREATE TRIGGER trg_usuarios_atualizado_em BEFORE UPDATE ON public.usuarios FOR EACH ROW EXECUTE FUNCTION private.atualizar_timestamp();
CREATE PUBLICATION supabase_realtime;
`);
const tabelas=['usuarios','lembretes','checkins_lembrete','configuracoes_saudacao','consentimentos','conversas_ara','notificacoes_seguranca','rede_apoio','tokens_pareamento'];
const sensiveis=tabelas.filter(t=>t!=='usuarios');
for(const t of tabelas) await pg.exec(`ALTER TABLE public.${t} ENABLE ROW LEVEL SECURITY;`);
await pg.exec(`GRANT SELECT,INSERT ON public.usuarios TO authenticated;
GRANT UPDATE(id_local,nome,sobrenome,data_nascimento,telefone,perfil_acessibilidade,tamanho_fonte,alto_contraste,modo_escuro,biometria_habilitada,modo_assistido_ativo,onboarding_concluido,excluido_em) ON public.usuarios TO authenticated;
CREATE POLICY usuarios_select_proprio ON public.usuarios FOR SELECT TO authenticated USING (auth.uid()=id);
CREATE POLICY usuarios_insert_proprio ON public.usuarios FOR INSERT TO authenticated WITH CHECK (auth.uid()=id);
CREATE POLICY usuarios_update_proprio ON public.usuarios FOR UPDATE TO authenticated USING (auth.uid()=id) WITH CHECK (auth.uid()=id);
GRANT SELECT ON public.notificacoes_seguranca,public.rede_apoio,public.tokens_pareamento TO authenticated;
GRANT UPDATE(lida) ON public.notificacoes_seguranca TO authenticated;
CREATE POLICY notificacoes_destinatario_select ON public.notificacoes_seguranca FOR SELECT TO authenticated USING (auth.uid()=cuidador_principal_id);
CREATE POLICY notificacoes_destinatario_update ON public.notificacoes_seguranca FOR UPDATE TO authenticated USING (auth.uid()=cuidador_principal_id) WITH CHECK (auth.uid()=cuidador_principal_id);
CREATE POLICY rede_apoio_pessoas_vinculadas ON public.rede_apoio FOR SELECT TO authenticated USING (auth.uid() IN (usuario_id,cuidador_id));
CREATE POLICY tokens_somente_gerador ON public.tokens_pareamento FOR SELECT TO authenticated USING (auth.uid()=gerado_por);`);
for(const t of ['lembretes','checkins_lembrete','configuracoes_saudacao','consentimentos','conversas_ara'])
 await pg.exec(`GRANT SELECT,INSERT,UPDATE,DELETE ON public.${t} TO authenticated;
 CREATE POLICY ${t==='configuracoes_saudacao'?'config_saudacao_dono':t==='checkins_lembrete'?'checkins_dono':t+'_dono'} ON public.${t} FOR ALL TO authenticated USING (auth.uid()=usuario_id) WITH CHECK (auth.uid()=usuario_id);`);
for(const t of ['lembretes','checkins_lembrete']) await pg.exec(`CREATE POLICY ${t==='lembretes'?'lembretes_cuidador_leitura':'checkins_cuidador_leitura'} ON public.${t} FOR SELECT TO authenticated USING (private.tem_visao_agenda(usuario_id));`);
await pg.exec(`GRANT ALL ON ALL TABLES IN SCHEMA public TO service_role;
GRANT EXECUTE ON FUNCTION public.remover_vinculo_apoio(uuid) TO service_role;
GRANT anon,authenticated,service_role TO postgres;`);
const snapshotSql=read('docs/AMPARA_SUPABASE_SEGURANCA_02_SNAPSHOT.sql');
const emergencia=read('docs/AMPARA_SUPABASE_SEGURANCA_02_REVERSAO.sql');
const historica=read('docs/AMPARA_SUPABASE_SEGURANCA_02_HISTORICA_BLOQUEADA.sql');
const snapshot=async()=> (await pg.query(snapshotSql)).rows[0].snapshot_reversao;
const rows=async t=>(await pg.query(`SELECT * FROM public.${t} ORDER BY 1`)).rows;
async function aborta(sql,codigo='P0001') {
 let erro;
 try { await pg.exec(sql); } catch(e) { erro=e; await pg.exec('ROLLBACK'); }
 assert.equal(erro?.code,codigo,erro?.message ?? 'Esperava aborto');
}
const restaurar=backup=>historica
 .replace("confirmacao text := 'BLOQUEADO'", "confirmacao text := 'AUTORIZADA_RESTAURACAO_HISTORICA'")
 .replace('backup jsonb := NULL::jsonb', `backup jsonb := $snapshot_fixture$${JSON.stringify(backup)}$snapshot_fixture$::jsonb`);
let backup;
await caso('snapshot-literal-completo-sem-registros-pessoais',async()=>{
 backup=await snapshot();
 assert.equal(backup.tabelas.length,9);assert.equal(backup.funcoes.length,10);
 assert.equal(backup.triggers.length,6);assert.equal(backup.politicas.length,14);
 assert.equal(backup.publicacoes[0].tabelas.length,0);
 assert.equal(backup.funcoes.filter(f=>f.restaurar).length,3);
});
await caso('reproducao-local-estrutural-notificacao-sem-consentimento',async()=>{
 await pg.exec(`INSERT INTO public.checkins_lembrete VALUES ('${a}','${a}','${a}','concluido')`);
 assert.equal((await cliente(c,true,'SELECT id FROM public.notificacoes_seguranca')).rows.length,1);
 assert.equal((await cliente(c,false,'SELECT id FROM public.lembretes')).rows.length,0);
});
const dadosAntes={};for(const t of tabelas)dadosAntes[t]=await rows(t);
await caso('sql-exato-revisado-compila-aplica-e-reaplica',async()=>{await pg.exec(proposta);await pg.exec(proposta);});
await caso('todas-as-nove-tabelas-sem-perda-de-dados',async()=>{
 for(const t of tabelas)assert.deepEqual(await rows(t),dadosAntes[t]);
});
await caso('triggers-owners-rpcs-e-publicacao-vazia-preservados',async()=>{
 const atual=await snapshot();assert.deepEqual(atual.triggers,backup.triggers);
 assert.deepEqual(atual.publicacoes,backup.publicacoes);
 assert.deepEqual(atual.funcoes.filter(f=>!f.restaurar),backup.funcoes.filter(f=>!f.restaurar));
 for(const t of atual.tabelas)assert.equal(t.owner,'postgres');
});
await caso('perfil-proprio-minimo-anonimo-permanente-e-nega-outro',async()=>{
 for(const anonima of [true,false]) {
  assert.equal((await cliente(a,anonima,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[a])).rows.length,1);
  assert.equal((await cliente(a,anonima,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[b])).rows.length,0);
  await proibido(a,anonima,'SELECT nome FROM public.usuarios');
  await proibido(a,anonima,'SELECT * FROM public.usuarios');
 }
 await proibido(a,true,'SELECT id,id_local FROM public.usuarios',[],'anon');
});
await caso('insert-cinco-campos-e-releitura-sem-returning-adicional',async()=>{
 await cliente(d,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,true)',[d,'Ficticio D','assistido']);
 const perfil=(await cliente(d,true,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[d])).rows;
 assert.equal(perfil.length,1);assert.equal(perfil[0].id_local,d);
 await proibido(null,true,'SELECT public.remover_vinculo_apoio($1)',[a]);
});
await caso('identidade-invalida-campos-extra-update-delete-negados',async()=>{
 await proibido(d,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,true)',[b,'Ficticio','assistido']);
 await proibido(d,true,'UPDATE public.usuarios SET id_local=$1 WHERE id=$2',[b,d]);
 await proibido(d,true,'UPDATE public.usuarios SET papel=$1 WHERE id=$2',['cuidador',d]);
 await proibido(d,true,'UPDATE public.usuarios SET nome=$1 WHERE id=$2',['Alterado',d]);
 await proibido(d,true,'DELETE FROM public.usuarios WHERE id=$1',[d]);
 const e='00000000-0000-4000-8000-000000000005';
 await pg.query('INSERT INTO auth.users(id) VALUES ($1)',[e]);
 for(const [nome,onboarding] of [['',true],['Ficticio E',false]]) {
  await proibido(e,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,$4)',[e,nome,'assistido',onboarding]);
 }
 await proibido(e,true,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido,sobrenome) VALUES ($1,$1,$2,$3,true,$4)',[e,'Ficticio E','assistido','extra']);
 await cliente(e,false,'INSERT INTO public.usuarios(id,id_local,nome,papel,onboarding_concluido) VALUES ($1,$1,$2,$3,true)',[e,'Ficticio E','cuidador']);
 assert.equal((await cliente(e,false,'SELECT id,id_local FROM public.usuarios WHERE id=$1',[e])).rows.length,1);
});
await caso('oito-tabelas-negadas-proprias-alheias-anonimas-permanentes',async()=>{
 for(const t of sensiveis)for(const id of [a,b,c])for(const anonima of [true,false])await proibido(id,anonima,`SELECT * FROM public.${t}`);
 await proibido(c,true,'UPDATE public.notificacoes_seguranca SET lida=true');
});
await caso('historico-negado-antes-depois-da-revogacao-e-vinculo-inativo',async()=>{
 for(const estado of ['sem_consentimento','consentido','revogado','inativo']) {
  await pg.exec('DELETE FROM public.consentimentos');
  await pg.query('UPDATE public.rede_apoio SET status=$1',[estado==='inativo'?'removido':'ativo']);
  if(estado!=='sem_consentimento')await pg.query('INSERT INTO public.consentimentos VALUES ($1,$2,$3,true,$4)',[a,a,'compartilhamento_cuidador',estado==='revogado'?'2026-10-17T00:00:00Z':null]);
  for(const anonima of [true,false])await proibido(c,anonima,'SELECT id FROM public.notificacoes_seguranca');
 }
});
await caso('produtores-suspensos-nao-registram-novos-eventos',async()=>{
 await pg.exec(`INSERT INTO public.checkins_lembrete VALUES ('${b}','${b}','${b}','atrasado');
 UPDATE public.rede_apoio SET status='ativo'; UPDATE public.rede_apoio SET status='removido';`);
 assert.deepEqual(await rows('notificacoes_seguranca'),dadosAntes.notificacoes_seguranca);
});
await caso('cancelamento-proprio-anonimo-e-cuidador-permanente-nao-participante-negado',async()=>{
 await pg.exec("UPDATE public.rede_apoio SET status='ativo',removido_em=NULL");
 assert.equal((await cliente(b,false,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,false);
 assert.equal((await cliente(a,true,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,true);
 assert.equal((await cliente(a,true,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,false);
 await pg.exec("UPDATE public.rede_apoio SET status='ativo',removido_em=NULL");
 assert.equal((await cliente(c,false,'SELECT public.remover_vinculo_apoio($1) AS ok',[a])).rows[0].ok,true);
 await proibido(a,true,`SELECT public.remover_vinculo_apoio('${a}')`,[],'anon');
});
await caso('quatro-rpcs-permanecem-fechadas',async()=>{
 for(const sql of [`SELECT public.gerar_token_pareamento('${a}')`,`SELECT public.consumir_token_pareamento('fixture')`,
 `SELECT public.definir_cuidador_principal('${a}')`,'SELECT public.listar_pessoas_apoiadas()'])for(const anonima of [true,false])await proibido(c,anonima,sql);
});
await caso('quarentena-restritiva-resiste-a-grant-permissivo-acidental',async()=>{
 await pg.exec('GRANT SELECT,INSERT,UPDATE,DELETE ON public.lembretes TO authenticated');
 assert.equal((await cliente(a,false,'SELECT * FROM public.lembretes')).rows.length,0);
 await proibido(a,false,'INSERT INTO public.lembretes VALUES ($1,$2,$3)',[d,a,'medicamento']);
 assert.equal((await cliente(a,false,"UPDATE public.lembretes SET tipo='compromisso' RETURNING id")).rows.length,0);
 assert.equal((await cliente(a,false,'DELETE FROM public.lembretes RETURNING id')).rows.length,0);
 await pg.exec(proposta);
});
await caso('reversao-emergencia-reconsolida-sem-reabrir-dados',async()=>{
 assert.ok(emergencia.endsWith(proposta));
 await pg.exec('GRANT SELECT(nome),UPDATE(nome) ON public.usuarios TO authenticated');
 await pg.exec(emergencia);await proibido(a,true,'SELECT nome FROM public.usuarios');
 await proibido(c,false,'SELECT id FROM public.notificacoes_seguranca');
});
await caso('historica-bloqueada-sem-snapshot-autorizacao',async()=>{await aborta(historica);});
await caso('reversao-historica-exata-semantica-acls-funcoes-politicas-sem-perda',async()=>{
 const dados={};for(const t of tabelas)dados[t]=await rows(t);
 await pg.exec(restaurar(backup));
 const depois=await snapshot();
 const semAclBruta=funcoes=>funcoes.map(({acl,...f})=>f);
 assert.deepEqual(semAclBruta(depois.funcoes),semAclBruta(backup.funcoes));assert.deepEqual(depois.politicas,backup.politicas);
 for(const t of depois.tabelas) {
  const antes=backup.tabelas.find(x=>x.nome===t.nome);
  assert.deepEqual(t.grants,antes.grants);
  for(const col of t.colunas)assert.deepEqual(col.grants,antes.colunas.find(x=>x.nome===col.nome).grants);
 }
 for(const t of tabelas)assert.deepEqual(await rows(t),dados[t]);
 assert.equal((await cliente(c,true,'SELECT id FROM public.notificacoes_seguranca')).rows.length,1,'Historica reabre a leitura insegura: nao usar em producao');
 await pg.exec(proposta);
});
await caso('historica-aborta-alteracao-concorrente-na-rpc-sem-perda-atomica',async()=>{
 await pg.exec('GRANT EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) TO authenticated');
 await aborta(restaurar(backup));
 await pg.exec('REVOKE EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) FROM authenticated');
 await proibido(c,false,'SELECT id FROM public.notificacoes_seguranca');
});
await caso('guards-abortam-rpc-permissiva-ausente-trigger-publicacao-e-view',async()=>{
 const cenarios=[
 ["ALTER FUNCTION public.remover_vinculo_apoio(uuid) SECURITY INVOKER","ALTER FUNCTION public.remover_vinculo_apoio(uuid) SECURITY DEFINER"],
 ["DROP POLICY usuarios_select_proprio ON public.usuarios","CREATE POLICY usuarios_select_proprio ON public.usuarios FOR SELECT TO authenticated USING (auth.uid()=id)"],
 ["ALTER TABLE public.checkins_lembrete DISABLE TRIGGER trg_notif_checkins","ALTER TABLE public.checkins_lembrete ENABLE TRIGGER trg_notif_checkins"],
 ["ALTER PUBLICATION supabase_realtime ADD TABLE public.usuarios","ALTER PUBLICATION supabase_realtime DROP TABLE public.usuarios"],
 ["CREATE VIEW public.fixture AS SELECT id FROM public.usuarios","DROP VIEW public.fixture"],
 ["GRANT EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) TO authenticated","REVOKE EXECUTE ON FUNCTION public.gerar_token_pareamento(uuid) FROM authenticated"]
 ];
 for(const [criar,desfazer]of cenarios){
  await pg.exec(criar);
  if(criar.includes('SECURITY INVOKER'))await pg.exec(propostaOriginal); // Original nao detecta a quebra do cancelamento.
  await aborta(proposta);await pg.exec(desfazer);await pg.exec(proposta);
 }
});
await caso('guard-corpo-cancelamento-divergente-sem-alterar-rpc',async()=>{
 const def=(await snapshot()).funcoes.find(x=>x.assinatura==='public.remover_vinculo_apoio(uuid)').definicao;
 await pg.exec("CREATE OR REPLACE FUNCTION public.remover_vinculo_apoio(p_rede_apoio_id uuid) RETURNS boolean LANGUAGE plpgsql SECURITY DEFINER SET search_path='' AS $$ BEGIN RETURN true; END $$");
 await aborta(proposta);await pg.exec(def);await pg.exec(proposta);
});
await caso('poscondicao-maintain-herdado-aborta-sem-confirmar-mudancas',async()=>{
 await pg.exec('CREATE ROLE fixture_maintain; GRANT MAINTAIN ON public.usuarios TO fixture_maintain; GRANT fixture_maintain TO authenticated');
 await pg.exec(propostaOriginal); // Falha de cobertura comprovada: MAINTAIN herdado nao e detectado.
 assert.equal((await pg.query("SELECT has_table_privilege('authenticated','public.usuarios','MAINTAIN') AS ok")).rows[0].ok,true);
 const antes=await snapshot();await aborta(proposta);assert.deepEqual((await snapshot()).tabelas,antes.tabelas);
 await pg.exec('REVOKE fixture_maintain FROM authenticated; REVOKE MAINTAIN ON public.usuarios FROM fixture_maintain; DROP ROLE fixture_maintain');
 await pg.exec(proposta);
});
await caso('heranca-na-direcao-cliente-admin-aborta-sem-confundir-membros',async()=>{
 await pg.exec('GRANT service_role TO authenticated');await aborta(proposta);await pg.exec('REVOKE service_role FROM authenticated');await pg.exec(proposta);
});
await caso('referencia-literal-das-tres-funcoes-preservada-e-bloqueada',async()=>{
 const arquivo=read('docs/AMPARA_SUPABASE_SEGURANCA_02_FUNCOES_ORIGINAIS_REFERENCIA.sql');
 for(const nome of ['private.notificar_checkin','private.notificar_mudanca_rede','private.tem_visao_agenda'])assert.ok(arquivo.includes(extrair(complementar,nome).trim()));
 await aborta(arquivo);
});
console.log('Motor local: '+(await pg.query('SELECT version() AS v')).rows[0].v.split(' on ')[0]);
console.log(`VALIDADO LOCALMENTE: ${testes} grupos; claims simuladas; zero chamadas Supabase.`);
} catch(e) {
 console.error(`FALHA LOCAL: ${e.name}; codigo=${e.code ?? 'assert'}; ${e.message}`);
 process.exitCode=1;
} finally { await pg.close(); }
