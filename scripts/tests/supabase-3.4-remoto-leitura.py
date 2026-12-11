#!/usr/bin/env python3
"""Preparado, nao executado remotamente. Somente GET Auth/PostgREST.
Recebe arquivo privado FORA do projeto; nunca cria identidades, chama RPC ou escreve.
Nao substitui fixtures comprovadas nem a matriz de revogacao antes/depois.
"""
import argparse
import base64
import json
import os
from pathlib import Path
import stat
import sys
import urllib.error
import urllib.parse
import urllib.request

TABELAS = ('lembretes', 'checkins_lembrete', 'configuracoes_saudacao', 'consentimentos',
           'conversas_ara', 'notificacoes_seguranca', 'rede_apoio', 'tokens_pareamento')

class Falha(Exception):
    pass

class SemRedirecionamento(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None  # Nao encaminhar Authorization a outro destino.

def claims(token):
    if not isinstance(token, str) or '\n' in token or '\r' in token:
        raise Falha('Credencial invalida; nenhum valor foi registrado.')
    partes = token.split('.')
    if len(partes) != 3:
        raise Falha('Sessao JWT invalida.')
    try:
        return json.loads(base64.urlsafe_b64decode(partes[1] + '=' * (-len(partes[1]) % 4)))
    except Exception:
        raise Falha('Formato JWT invalido.') from None

def get(url, chave, token):
    req = urllib.request.Request(url, headers={'apikey': chave, 'Authorization': 'Bearer ' + token}, method='GET')
    try:
        with urllib.request.build_opener(SemRedirecionamento()).open(req, timeout=20) as resposta:
            corpo = resposta.read(1_000_000)
            return resposta.status, json.loads(corpo)
    except urllib.error.HTTPError as erro:
        # Nunca imprimir corpo, headers ou o objeto de excecao.
        return erro.code, None
    except Exception:
        raise Falha('Falha de transporte/formato; detalhes sensiveis omitidos.') from None

def executar(caminho):
    p = Path(caminho).resolve()
    projeto = Path(__file__).resolve().parents[2]
    if p.is_relative_to(projeto):
        raise Falha('Arquivo de credenciais deve ficar fora do projeto.')
    info = p.stat()
    if info.st_uid != os.getuid() or stat.S_IMODE(info.st_mode) & 0o077:
        raise Falha('Arquivo deve pertencer ao usuario e ter permissao 600 ou mais restritiva.')
    conf = json.loads(p.read_text())
    url = conf.get('url', '').rstrip('/')
    endereco = urllib.parse.urlsplit(url)
    if endereco.scheme != 'https' or not endereco.hostname or endereco.username or endereco.password or endereco.query or endereco.fragment or endereco.path:
        raise Falha('Usar apenas origem HTTPS do projeto.')
    chave = conf.get('publishable_key', '')
    if not chave.startswith('sb_publishable_'):
        raise Falha('Somente chave publicavel; chaves administrativas sao proibidas.')
    sessoes = conf.get('sessions', [])
    if len(sessoes) < 2:
        raise Falha('Fornecer ao menos duas sessoes reais de usuarios distintos.')
    validadas = []
    for indice, entrada in enumerate(sessoes, 1):
        token = entrada.get('access_token')
        c = claims(token)
        if c.get('role') != 'authenticated' or c.get('iss', '').rstrip('/') != url + '/auth/v1':
            raise Falha('Papel/emissor inesperado; sessao administrativa ou de outro projeto rejeitada.')
        status, user = get(url + '/auth/v1/user', chave, token)
        if status != 200 or not isinstance(user, dict) or user.get('id') != c.get('sub'):
            raise Falha('Auth nao validou a sessao; nao reutilizar UUID isolado.')
        if type(c.get('is_anonymous')) is not bool or user.get('is_anonymous') is not c.get('is_anonymous'):
            raise Falha('Tipo de identidade indeterminado/divergente; revisar sem expor JWT.')
        if entrada.get('expect_anonymous') is not c['is_anonymous']:
            raise Falha('Identidade nao corresponde ao caso de teste declarado.')
        validadas.append((indice, token, user['id']))
    if len({u for _, _, u in validadas}) != len(validadas):
        raise Falha('Sessoes devem corresponder a usuarios distintos.')
    for indice, token, uid in validadas:
        consulta = urllib.parse.urlencode({'select': 'id,id_local', 'id': 'eq.' + uid})
        status, rows = get(url + '/rest/v1/usuarios?' + consulta, chave, token)
        if status != 200 or not isinstance(rows, list) or len(rows) != 1 or rows[0].get('id') != uid or not rows[0].get('id_local'):
            raise Falha('Perfil minimo proprio nao confirmado; nao criar outro automaticamente.')
        for _, _, outro in validadas:
            if outro == uid:
                continue
            q = urllib.parse.urlencode({'select': 'id,id_local', 'id': 'eq.' + outro})
            s, r = get(url + '/rest/v1/usuarios?' + q, chave, token)
            if s != 200 or r != []:
                raise Falha('Isolamento de perfil reprovado; conteudo omitido.')
        for tabela in TABELAS:
            s, r = get(url + '/rest/v1/' + tabela + '?select=id&limit=1', chave, token)
            if not (s == 403 or (s == 200 and r == [])):
                raise Falha('Contencao nao confirmada numa tabela protegida; conteudo omitido.')
        print(f'OK sessao {indice}: perfil proprio e negacoes de leitura na contencao')
    print('Somente leituras verificadas. Controle positivo de fixtures, escrita, RPC, Realtime e revogacao temporal continuam separados.')

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('arquivo_privado', help='JSON privado fora do repositorio, permissao 600')
    args = parser.parse_args()
    try:
        executar(args.arquivo_privado)
    except Exception:
        print('REPROVADO/NAO EXECUTADO: configuracao, sessao, transporte ou autorizacao nao confirmada; detalhes omitidos.', file=sys.stderr)
        return 1
    return 0

if __name__ == '__main__':
    sys.exit(main())
