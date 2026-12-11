"""Unittest do executor; nenhum teste deste arquivo faz chamadas de rede."""
import contextlib
import importlib.util
import io
import json
import base64
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

spec=importlib.util.spec_from_file_location('harness',Path(__file__).with_name('supabase-3.4-remoto-leitura.py'))
h=importlib.util.module_from_spec(spec);spec.loader.exec_module(h)

class HarnessTest(unittest.TestCase):
    def conf(self):
        def token(uid,role='authenticated'):
            c={'sub':uid,'role':role,'is_anonymous':True,'iss':'https://fixture.invalid/auth/v1'}
            return 'fixture.'+base64.urlsafe_b64encode(json.dumps(c).encode()).decode().rstrip('=')+'.fixture'
        return {'url':'https://fixture.invalid','publishable_key':'sb_publishable_fixture',
                'sessions':[{'access_token':token(uid),'expect_anonymous':True} for uid in ['a','b']]}
    def arquivo(self,dir,conf):
        p=Path(dir)/'privado.json';p.write_text(json.dumps(conf));p.chmod(0o600);return p
    def test_fluxo_so_leituras_sem_exibir_tokens(self):
        conf=self.conf();urls=[]
        def get(url,chave,token):
            urls.append(url);uid=h.claims(token)['sub']
            if url.endswith('/auth/v1/user'):return 200,{'id':uid,'is_anonymous':True}
            if '/usuarios?' in url:
                return 200,([{'id':uid,'id_local':'fixture'}] if ('eq.'+uid) in url else [])
            return 403,None
        with tempfile.TemporaryDirectory(prefix='ampara34-') as d:
            saida=io.StringIO()
            with patch.object(h,'get',side_effect=get),contextlib.redirect_stdout(saida):h.executar(self.arquivo(d,conf))
            for s in conf['sessions']:self.assertNotIn(s['access_token'],saida.getvalue())
            self.assertNotIn(conf['publishable_key'],saida.getvalue())
            self.assertTrue(all('/auth/v1/user' in u or '/rest/v1/' in u for u in urls))
            self.assertTrue(all('/rpc/' not in u for u in urls))
    def test_chave_administrativa_rejeitada_antes_da_rede(self):
        conf=self.conf();conf['publishable_key']='sb_secret_fixture'
        with tempfile.TemporaryDirectory(prefix='ampara34-') as d,patch.object(h,'get') as get:
            with self.assertRaises(h.Falha):h.executar(self.arquivo(d,conf))
            get.assert_not_called()
    def test_arquivo_publico_e_arquivo_no_projeto_rejeitados(self):
        with tempfile.TemporaryDirectory(prefix='ampara34-') as d,patch.object(h,'get') as get:
            p=self.arquivo(d,self.conf());p.chmod(0o644)
            with self.assertRaises(h.Falha):h.executar(p)
            with self.assertRaises(h.Falha):h.executar(__file__)
            get.assert_not_called()
    def test_jwt_administrativo_rejeitado_antes_de_auth(self):
        conf=self.conf();c={'sub':'fixture','role':'service_role','iss':'https://fixture.invalid/auth/v1'}
        conf['sessions'][0]['access_token']='x.'+base64.urlsafe_b64encode(json.dumps(c).encode()).decode().rstrip('=')+'.x'
        with tempfile.TemporaryDirectory(prefix='ampara34-') as d,patch.object(h,'get') as get:
            with self.assertRaises(h.Falha):h.executar(self.arquivo(d,conf))
            get.assert_not_called()
    def test_redirecionamento_nao_repassa_credencial(self):
        self.assertIsNone(h.SemRedirecionamento().redirect_request(None,None,302,'',{},'https://outro.invalid'))

if __name__=='__main__':unittest.main()
