"""Laboratorio Supabase REAL e LOCAL. Nunca aceita URL remota ou cria mais de 3 contas.

Usa status-final.json privado produzido pelo CLI no laboratorio autorizado.
Saida publica: apenas casos/status/codigos/contagens. Sessoes ficam no journal 0600.
Nao reexecutar se houver operacao pendente: conferir banco/journal antes da retomada.
"""
import datetime
import hashlib
import json
import os
from pathlib import Path
import secrets
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request
import uuid

ROOT = Path(__file__).resolve().parents[2]
LAB = Path('/tmp/ampara-supabase343-lab')
STATE = Path('/tmp/ampara-supabase343-state')
PSQL = next(STATE.glob('cache/stack/slim-services/postgres/*/linux-amd64/*/bin/psql'))
CONFIG = json.loads((LAB / 'status-final.json').read_text())['env']
API = CONFIG['API_URL']
DB = urllib.parse.urlparse(CONFIG['DB_URL'])
for url in [API, CONFIG['REST_URL'], CONFIG['DB_URL']]:
    assert urllib.parse.urlparse(url).hostname == '127.0.0.1', 'Somente loopback autorizado'
assert DB.username == 'postgres'
JOURNAL = LAB / 'ensaio-journal.json'
state = json.loads(JOURNAL.read_text()) if JOURNAL.exists() else {'contas': {}, 'done': [], 'http': [], 'ids': {}}
PUBLIC = ROOT / 'docs/evidencias-supabase-3.4.3.json'


def save():
    tmp = JOURNAL.with_suffix('.tmp')
    tmp.write_text(json.dumps(state))
    tmp.chmod(0o600)
    tmp.replace(JOURNAL)


def public():
    PUBLIC.write_text(json.dumps({
        'ambiente': 'Supabase nativo local; Auth/JWT/PostgREST reais; sem claims simuladas',
        'concluidos': state['done'], 'http': state['http'],
        'erro': state.get('erro'), 'versoes': state.get('versoes'),
        'snapshot_sha256': state.get('snapshot_sha256'),
        'integridade': state.get('integridade'),
        'incidentes': state.get('incidentes', []),
    }, ensure_ascii=False, indent=2) + '\n')


def literal(v):
    return "'" + str(v).replace("'", "''") + "'"


def sql(statement, scalar=False):
    env = os.environ.copy()
    for key in ['PGSERVICE', 'PGSERVICEFILE', 'PGOPTIONS']:
        env.pop(key, None)
    env.update(PGHOST='127.0.0.1', PGPORT=str(DB.port), PGUSER='postgres',
               PGDATABASE=DB.path.lstrip('/'), PGPASSWORD=urllib.parse.unquote(DB.password), PGSSLMODE='disable')
    r = subprocess.run([str(PSQL), '-X', '-qAt', '-v', 'ON_ERROR_STOP=1'],
                       input=statement, text=True, capture_output=True, env=env)
    if r.returncode:
        error = LAB / 'ultimo-erro-sql.log'
        error.write_text(r.stderr)
        error.chmod(0o600)
        raise RuntimeError('SQL_LOCAL_ERRO; diagnostico privado no laboratorio')
    return r.stdout.strip() if scalar else r.stdout


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


http = urllib.request.build_opener(urllib.request.ProxyHandler({}), NoRedirect())


def request(method, route, label=None, body=None, expected=None, record=True):
    assert route.startswith(('/auth/v1/', '/rest/v1/'))
    headers = {'apikey': CONFIG['ANON_KEY'], 'Content-Type': 'application/json'}
    if label:
        headers['Authorization'] = 'Bearer ' + state['contas'][label]['session']['access_token']
    if method in ['POST', 'PATCH', 'DELETE'] and route.startswith('/rest/'):
        headers['Prefer'] = 'return=minimal'
    req = urllib.request.Request(API + route, method=method, headers=headers,
                                 data=None if body is None else json.dumps(body).encode())
    try:
        with http.open(req, timeout=30) as r:
            status, raw = r.status, r.read()
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read()
    result = json.loads(raw) if raw else None
    if record:
        state['http'].append({'caso': state.get('pending'), 'metodo': method,
                              'recurso': route.split('?')[0], 'sujeito': label or 'anon_sem_sessao',
                              'status': status, 'codigo': result.get('code') if isinstance(result, dict) else None,
                              'linhas': len(result) if isinstance(result, list) else None})
        save()
    if expected is not None:
        assert status in expected, f'HTTP inesperado {status}; esperado {expected}'
    return status, result


def case(name, fn):
    if name in state['done']:
        return
    assert not state.get('pending'), 'Operacao pendente: conferir evidencias locais antes de retomar'
    state['pending'] = name
    save()
    fn()
    state['done'].append(name)
    state.pop('pending')
    state.pop('erro', None)
    save()
    public()
    print('OK ' + name, flush=True)


def fixture_id(name):
    if name not in state['ids']:
        state['ids'][name] = str(uuid.uuid4())
        save()
    return state['ids'][name]


def user(label):
    return state['contas'][label]['session']['user']['id']


def create_accounts():
    assert sql('SELECT count(*) FROM auth.users;', True) == '0', 'Nao repetir criacao de identidades'
    for label in ['A', 'B', 'C']:
        assert label not in state['contas'], 'Conta ou operacao ja existente'
        account = {'senha': secrets.token_urlsafe(24)}
        state['contas'][label] = account
        save()  # Reserva ANTES de Auth; falha incerta nunca repete signup.
        payload = {} if label == 'C' else {'email': f'ampara343-{label.lower()}@example.test', 'password': account['senha']}
        _, session = request('POST', '/auth/v1/signup', body=payload, expected=[200])
        assert session.get('access_token') and session['user']['is_anonymous'] == (label == 'C')
        account['session'] = session
        save()
        if label != 'C':
            _, session = request('POST', '/auth/v1/token?grant_type=password', body=payload, expected=[200])
            assert session['user']['id'] == account['session']['user']['id']
            account['session'] = session
            save()
        _, validated = request('GET', '/auth/v1/user', label, expected=[200])
        assert validated['id'] == user(label)
    assert sql('SELECT count(*) FROM auth.users;', True) == '3'


def perfil(label):
    return {'id': user(label), 'id_local': fixture_id('local_' + label),
            'nome': 'Ficticio ' + label, 'papel': 'assistido' if label == 'A' else 'cuidador',
            'onboarding_concluido': True}


def read_own(label):
    _, rows = request('GET', '/rest/v1/usuarios?select=id,id_local&id=eq.' + user(label), label, expected=[200])
    assert rows == [{'id': user(label), 'id_local': fixture_id('local_' + label)}]


def initial_profiles():
    for label in ['A', 'B']:
        request('POST', '/rest/v1/usuarios', label, perfil(label), [201])
        read_own(label)
    _, rows = request('GET', '/rest/v1/usuarios?select=id,id_local', 'C', expected=[200])
    assert rows == []  # Reservar primeiro INSERT de C para depois da contencao.


def create_fixtures():
    for label in ['A', 'B']:
        request('POST', '/rest/v1/lembretes', label, {
            'id': fixture_id('lem_' + label), 'usuario_id': user(label), 'tipo': 'medicamento',
            'nome': 'Lembrete sintetico ' + label, 'data_hora': '2030-01-01T10:00:00Z'}, [201])
    for label in ['B', 'C']:
        _, rows = request('GET', '/rest/v1/lembretes?select=id&usuario_id=eq.' + user('A'), label, expected=[200])
        assert rows == []
    _, rows = request('GET', '/rest/v1/lembretes?select=id&usuario_id=eq.' + user('A'), 'A', expected=[200])
    assert len(rows) == 1
    sql(f"INSERT INTO public.rede_apoio(id,usuario_id,cuidador_id,nivel_permissao,metodo_vinculo) VALUES ({literal(fixture_id('vinculo'))},{literal(user('A'))},{literal(user('B'))},'cuidador_principal','pareamento_presencial');")


def checkin(name, status='concluido'):
    request('POST', '/rest/v1/checkins_lembrete', 'A', {
        'id': fixture_id(name), 'usuario_id': user('A'), 'lembrete_id': fixture_id('lem_A'),
        'data_hora_prevista': '2030-01-' + ('01' if name == 'check_sem_consentimento' else '02') + 'T10:00:00Z',
        'data_hora_confirmacao': datetime.datetime.now(datetime.timezone.utc).isoformat(),
        'confirmado_via': 'manual', 'status': status}, [201])


def rows_for(label, table):
    return request('GET', '/rest/v1/' + table + '?select=id', label, expected=[200])[1]


def consent(value):
    sql(f"INSERT INTO public.consentimentos(usuario_id,tipo,aceito,aceito_em,revogado_em) VALUES ({literal(user('A'))},'compartilhamento_cuidador',true,now(),{'NULL' if value else 'now()'}) ON CONFLICT(usuario_id,tipo,versao_termo) DO UPDATE SET aceito=true,revogado_em={'NULL' if value else 'now()'};")


def before_no_consent():
    assert len(rows_for('B', 'lembretes')) == 1  # Somente o proprio lembrete B.
    checkin('check_sem_consentimento')
    assert len(rows_for('B', 'notificacoes_seguranca')) == 1


def before_revocation():
    consent(True)
    assert len(rows_for('B', 'lembretes')) == 2
    consent(False)
    assert len(rows_for('B', 'lembretes')) == 1
    assert len(rows_for('B', 'notificacoes_seguranca')) == 1
    sql("UPDATE public.rede_apoio SET status='removido',removido_em=now();")
    assert len(rows_for('B', 'notificacoes_seguranca')) == 1
    sql("UPDATE public.rede_apoio SET status='ativo',removido_em=NULL;")


def before_anonymous():
    assert len(rows_for('C', 'lembretes')) == 0
    assert len(rows_for('C', 'notificacoes_seguranca')) == 0


TABLES = ['usuarios', 'lembretes', 'checkins_lembrete', 'configuracoes_saudacao', 'consentimentos',
          'conversas_ara', 'notificacoes_seguranca', 'rede_apoio', 'tokens_pareamento']


def digest_rows():
    return {t: sql(f"SELECT md5(coalesce(jsonb_agg(to_jsonb(t) ORDER BY id)::text,'[]')) FROM public.{t} t;", True) for t in TABLES}


def snapshot_and_apply():
    snapshot = sql((ROOT / 'docs/AMPARA_SUPABASE_SEGURANCA_02_SNAPSHOT.sql').read_text(), True)
    meta = json.loads(snapshot)
    assert len(meta['tabelas']) == 9 and len(meta['funcoes']) == 10
    assert len(meta['politicas']) == 14 and len(meta['triggers']) == 6
    path = LAB / 'snapshot-antes.json'
    assert not path.exists(), 'Nao sobrescrever backup anterior'
    path.write_text(snapshot + '\n')
    path.chmod(0o600)
    state['snapshot_sha256'] = hashlib.sha256(path.read_bytes()).hexdigest()
    state['hashes_antes'] = digest_rows()
    state['identidades_antes'] = sql('SELECT md5(jsonb_agg(jsonb_build_object(\'id\',id,\'is_anonymous\',is_anonymous) ORDER BY id)::text) FROM auth.users;', True)
    save()
    sql((ROOT / 'docs/AMPARA_SUPABASE_SEGURANCA_02_REVISADO.sql').read_text())
    assert digest_rows() == state['hashes_antes']
    state['integridade'] = {'nove_tabelas_preservadas_na_aplicacao': True, 'quantidade_auth': 3}
    save()


def cross_profile():
    for a, b in [('A', 'B'), ('B', 'A'), ('C', 'A')]:
        _, rows = request('GET', '/rest/v1/usuarios?select=id,id_local&id=eq.' + user(b), a, expected=[200])
        assert rows == []
    request('GET', '/rest/v1/usuarios?select=id,id_local', expected=[401])


def minimum_after():
    # Primeiro perfil de C: prova INSERT real depois da contencao sem apagar
    # perfis/FKs ou criar uma quarta identidade. A/B ja possuem perfis anteriores.
    request('POST', '/rest/v1/usuarios', 'C', perfil('C'), [201])
    for label in ['A', 'B', 'C']:
        read_own(label)
        request('GET', '/rest/v1/usuarios?select=nome', label, expected=[403])
        request('PATCH', '/rest/v1/usuarios?id=eq.' + user(label), label, {'nome': 'Alteracao indevida'}, [403])


def sensitive_after():
    for label in ['A', 'B', 'C']:
        for table in TABLES[1:]:
            request('GET', '/rest/v1/' + table + '?select=id', label, expected=[403])
    request('PATCH', '/rest/v1/notificacoes_seguranca?cuidador_principal_id=eq.' + user('B'), 'B', {'lida': True}, [403])
    request('POST', '/rest/v1/lembretes', 'A', {
        'id': fixture_id('lem_negado'), 'usuario_id': user('A'), 'tipo': 'medicamento',
        'nome': 'Escrita sintetica negada', 'data_hora': '2030-02-01T10:00:00Z'}, [403])


def no_producers():
    count = sql('SELECT count(*) FROM public.notificacoes_seguranca;', True)
    sql("UPDATE public.checkins_lembrete SET status='atrasado'; UPDATE public.rede_apoio SET status='removido'; UPDATE public.rede_apoio SET status='ativo';")
    assert sql('SELECT count(*) FROM public.notificacoes_seguranca;', True) == count


def cancel_tests():
    route = '/rest/v1/rpc/remover_vinculo_apoio'
    body = {'p_rede_apoio_id': fixture_id('vinculo')}
    assert request('POST', route, 'C', body, [200])[1] is False
    assert request('POST', route, 'B', body, [200])[1] is True
    assert request('POST', route, 'B', body, [200])[1] is False
    sql("UPDATE public.rede_apoio SET status='ativo',removido_em=NULL;")
    assert request('POST', route, 'A', body, [200])[1] is True
    request('POST', route, body=body, expected=[401])


def emergency():
    before = digest_rows()
    sql('GRANT SELECT(nome) ON public.usuarios TO authenticated;')
    sql((ROOT / 'docs/AMPARA_SUPABASE_SEGURANCA_02_REVERSAO.sql').read_text())
    assert digest_rows() == before
    read_own('A')
    request('GET', '/rest/v1/usuarios?select=nome', 'A', expected=[403])
    request('GET', '/rest/v1/notificacoes_seguranca?select=id', 'B', expected=[403])


def blocked_rpcs():
    for label in ['A', 'B', 'C']:
        for name, body in [
            ('gerar_token_pareamento', {'p_gerado_por': user(label)}),
            ('consumir_token_pareamento', {'p_codigo': 'A1B2C3D4E5'}),
            ('definir_cuidador_principal', {'p_rede_apoio_id': fixture_id('vinculo')}),
            ('listar_pessoas_apoiadas', {}),
        ]:
            request('POST', '/rest/v1/rpc/' + name, label, body, [403])


def restrictive_rls_http():
    before = digest_rows()
    sql('GRANT SELECT ON ' + ','.join('public.' + t for t in TABLES[1:]) + ' TO authenticated;')
    try:
        for label in ['A', 'B', 'C']:
            for table in TABLES[1:]:
                assert rows_for(label, table) == []  # HTTP 200 vazio: RLS real, nao erro ACL.
    finally:
        sql((ROOT / 'docs/AMPARA_SUPABASE_SEGURANCA_02_REVERSAO.sql').read_text())
    assert digest_rows() == before
    request('GET', '/rest/v1/notificacoes_seguranca?select=id', 'B', expected=[403])


def anonymous_participant():
    count = sql('SELECT count(*) FROM public.notificacoes_seguranca;', True)
    sql(f"UPDATE public.rede_apoio SET cuidador_id={literal(user('C'))},status='ativo',removido_em=NULL;")
    body = {'p_rede_apoio_id': fixture_id('vinculo')}
    assert request('POST', '/rest/v1/rpc/remover_vinculo_apoio', 'C', body, [200])[1] is True
    sql(f"UPDATE public.rede_apoio SET cuidador_id={literal(user('B'))};")
    assert sql('SELECT count(*) FROM public.notificacoes_seguranca;', True) == count


def metadata_preserved():
    before = json.loads((LAB / 'snapshot-antes.json').read_text())
    after = json.loads(sql((ROOT / 'docs/AMPARA_SUPABASE_SEGURANCA_02_SNAPSHOT.sql').read_text(), True))
    assert before['triggers'] == after['triggers']
    assert before['publicacoes'] == after['publicacoes']
    assert [f for f in before['funcoes'] if not f['restaurar']] == [f for f in after['funcoes'] if not f['restaurar']]
    state['integridade'].update(triggers_publicacoes_rpcs_preservados=True,
                               quantidade_perfis_final=int(sql('SELECT count(*) FROM public.usuarios;', True)))


def nonempty_all_tables():
    # Completar apenas fixtures locais: evitar que um SELECT vazio em tabela
    # vazia seja confundido com prova de filtragem RLS de linhas existentes.
    for label in ['A', 'B']:
        sql(f"INSERT INTO public.configuracoes_saudacao(usuario_id) VALUES ({literal(user(label))});")
        sql(f"INSERT INTO public.conversas_ara(usuario_id,mensagem_usuario,resposta_ara) VALUES ({literal(user(label))},'Mensagem sintetica','Resposta sintetica');")
        code = 'A1B2C3D4E5' if label == 'A' else 'B1C2D3E4F5'
        sql(f"INSERT INTO public.tokens_pareamento(gerado_por,codigo,expira_em) VALUES ({literal(user(label))},{literal(code)},'2030-01-01T00:00:00Z');")
    for table in TABLES[1:]:
        assert int(sql(f'SELECT count(*) FROM public.{table};', True)) > 0
    sensitive_after()
    restrictive_rls_http()
    state['integridade']['oito_tabelas_com_linhas_antes_das_negacoes_finais'] = True


try:
    assert not state.get('pending'), 'Operacao anterior pendente: revisar journal/banco; nao repetir automaticamente'
    state.setdefault('versoes', {})['postgresql'] = sql('SHOW server_version;', True)
    save()
    case('schema_historico_e_ajuste01', lambda: (
        sql((ROOT / 'docs/AMPARA_SUPABASE_NOVO.sql').read_text()),
        sql((ROOT / 'docs/AMPARA_SUPABASE_AJUSTE_SEGURANCA_01.sql').read_text())))
    case('auth_real_A_B_permanentes_C_anonima_maximo3', create_accounts)
    case('perfil_minimo_insert_select_antes', initial_profiles)
    case('dados_proprios_e_cruzados_sem_vinculo', create_fixtures)
    case('notificacao_sem_consentimento_agenda_nega', before_no_consent)
    case('consentimento_revogacao_vinculo_inativo_historico_exposto', before_revocation)
    case('anonimo_sem_perfil_sem_dados_compartilhados_antes', before_anonymous)
    case('snapshot_literal_aplicacao_integridade', snapshot_and_apply)
    case('perfil_cruzado_negado_apos', cross_profile)
    case('perfil_minimo_select_update_campos_privados_apos', minimum_after)
    case('quarentena_oito_tabelas_ABC_historico_negado', sensitive_after)
    case('triggers_sem_novas_notificacoes', no_producers)
    case('cancelamento_participantes_terceiro_repeticao_sem_sessao', cancel_tests)
    case('emergencia_mantem_contencao_dados_preservados', emergency)
    case('quatro_rpcs_bloqueadas_ABC', blocked_rpcs)
    case('rls_restritiva_http200_vazio_mesmo_com_grant_acidental', restrictive_rls_http)
    case('cancelamento_participante_anonimo_sem_evento_sensivel', anonymous_participant)
    case('triggers_publicacoes_rpcs_identidades_preservados', metadata_preserved)
    case('oito_tabelas_preenchidas_negacoes_acl_e_rls_reais', nonempty_all_tables)
    assert sql('SELECT count(*) FROM auth.users;', True) == '3'
    assert sql('SELECT md5(jsonb_agg(jsonb_build_object(\'id\',id,\'is_anonymous\',is_anonymous) ORDER BY id)::text) FROM auth.users;', True) == state['identidades_antes']
    state['integridade']['identidades_preservadas_final'] = True
    save()
    public()
    print(f"CONCLUIDOS {len(state['done'])} grupos; {len(state['http'])} respostas HTTP reais locais; zero producao.")
except Exception as e:
    state['erro'] = {'tipo': type(e).__name__, 'caso': state.get('pending')}
    save()
    public()
    print('FALHA LOCAL: ' + type(e).__name__ + '; caso=' + str(state.get('pending')), file=sys.stderr)
    sys.exit(1)
