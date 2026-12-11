#!/usr/bin/env python3
"""Usa cofres A/B já existentes; não executar sobre AVD novo ou limpo."""
import pathlib,subprocess,time,re,json
serial='emulator-5586';out=pathlib.Path('.gradle/execucao-integrada/final27');out.mkdir(parents=True,exist_ok=True)
def adb(*args,timeout=60,check=True):
    r=subprocess.run(['adb','-s',serial,*args],text=True,capture_output=True,timeout=timeout)
    if check and r.returncode:raise RuntimeError('ADB: '+str(args[:3]))
    return r.stdout
for _ in range(360):
    if adb('shell','getprop','sys.boot_completed',check=False).strip()=='1':break
    time.sleep(1)
else:raise RuntimeError('Boot incompleto; não redefinir')
assert 'Ampara_Integrada27' in adb('emu','avd','name')
# Exigir sessões preservadas antes de qualquer instrumento capaz de criar fixture.
for arquivo in ('no_backup/identidade-online.enc','no_backup/fixture-b/identidade-online.enc'):
    assert int(adb('shell','run-as','com.example.ampara','stat','-c','%s',arquivo).strip())>0
for apk in ('app/build/outputs/apk/debug/app-debug.apk','app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'):
    assert 'Success' in adb('install','-r',apk,timeout=120)
def teste(fase):
    texto=adb('shell','am','instrument','-w','-e','class','com.example.ampara.IntegradaIdentidadeRealTest','-e','avdIsolado','Ampara_Integrada27','-e','fase',fase,'com.example.ampara.test/androidx.test.runner.AndroidJUnitRunner',timeout=240)
    (out/(fase+'.txt')).write_text(texto)
    print(fase,'OK' if 'OK (' in texto else 'FALHOU',flush=True)
    if 'OK (' not in texto or 'FAILURES!!!' in texto:raise RuntimeError('Instrumentado: '+fase)
    pid=adb('shell','pidof','com.example.ampara',check=False).strip()
    if not pid.isdigit():
        historico=adb('logcat','-d','-s','TestRunner:I')
        pids=re.findall(r'\s(\d+)\s+\d+\s+I TestRunner: started: fasesReproduziveisSemDuplicarIdentidades',historico)
        pid=pids[-1] if pids else ''
    if pid.isdigit():
        log=adb('logcat','-d','--pid='+pid)
        quantidade=len(re.findall(r'eyJ[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}',log))
        (out/('logcat-'+fase+'.json')).write_text(json.dumps({'escopo':'PID do teste após a fase; busca de JWT compacto','ocorrencias_jwt':quantidade})+'\n')
        assert quantidade==0,'JWT detectado; preservar somente contagem, não divulgar conteúdo'
    else:raise RuntimeError('PID do teste não identificado; inspeção de logs pendente')
def rede(estado):
    adb('shell','svc','wifi',estado);adb('shell','svc','data',estado);time.sleep(8)
rede('enable');adb('shell','input','keyevent','HOME');adb('shell','am','kill','com.example.ampara')
try:
    teste('confirmar')
    rede('disable');teste('alterar_offline')
finally:rede('enable')
adb('shell','input','keyevent','HOME');adb('shell','am','kill','com.example.ampara')
teste('nome_bloqueado')
print('FINAL27 CONCLUÍDO; mesmas identidades preservadas',flush=True)
