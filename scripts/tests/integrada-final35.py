#!/usr/bin/env python3
"""Retomada dirigida no mesmo AVD isolado; conserva dados e evidências anteriores."""
import pathlib, subprocess, time
serial='emulator-5564'
out=pathlib.Path('.gradle/execucao-integrada/final35');out.mkdir(parents=True,exist_ok=True)
def adb(*args,timeout=60,check=True):
    r=subprocess.run(['adb','-s',serial,*args],text=True,capture_output=True,timeout=timeout)
    if check and r.returncode: raise RuntimeError('ADB: '+str(args[:3]))
    return r.stdout
for _ in range(360):
    if adb('shell','getprop','sys.boot_completed',check=False).strip()=='1':break
    time.sleep(1)
else:raise RuntimeError('Boot incompleto; não redefinir')
assert 'Ampara_Integrada35' in adb('emu','avd','name')
for apk in ('app/build/outputs/apk/debug/app-debug.apk','app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'):
    assert 'Success' in adb('install','-r',apk,timeout=120)
def teste(nome,classe,fase=None):
    args=['shell','am','instrument','-w','-e','class',classe,'-e','avdIsolado','Ampara_Integrada35']
    if fase:args+=['-e','fase',fase]
    args+=['com.example.ampara.test/androidx.test.runner.AndroidJUnitRunner']
    texto=adb(*args,timeout=360);(out/(nome+'.txt')).write_text(texto)
    print(nome, 'OK' if 'OK (' in texto else 'FALHOU',flush=True)
    if 'OK (' not in texto or 'FAILURES!!!' in texto:raise RuntimeError('Instrumentado: '+nome)
teste('01-resistencia','com.example.ampara.ResistenciaGravacaoTest')
teste('02-regressao','com.example.ampara.SegurancaUiTest,com.example.ampara.SalvamentosScreenTest#dadosPessoaisAguardamResultadoEPreservamEdicaoNaFalha,com.example.ampara.AcessibilidadeUiTest')
adb('shell','pm','grant','com.example.ampara','android.permission.POST_NOTIFICATIONS')
adb('shell','appops','set','com.example.ampara','SCHEDULE_EXACT_ALARM','allow')
teste('03-alarmes-preparar','com.example.ampara.AlarmesLocaisTest','preparar')
adb('shell','input','keyevent','HOME');adb('shell','am','kill','com.example.ampara')
for i in range(7):
    time.sleep(20);print('Espera real',20*(i+1),'s',flush=True)
teste('04-alarmes-verificar','com.example.ampara.AlarmesLocaisTest','verificar')
teste('05-alarmes-restaurar','com.example.ampara.AlarmesLocaisTest','restaurar')
print('FINAL35 CONCLUÍDO',flush=True)
