#!/usr/bin/env python3
"""Somente AVD35 isolado existente; testes locais, sem limpeza nem chamadas remotas."""
import pathlib,subprocess
serial='emulator-5564';root=pathlib.Path('.gradle/redesign');root.mkdir(parents=True,exist_ok=True)
def adb(*args,timeout=90):
    r=subprocess.run(['adb','-s',serial,*args],capture_output=True,text=True,timeout=timeout)
    if r.returncode:raise RuntimeError('ADB: '+str(args[:3]))
    return r.stdout
assert 'Ampara_Integrada35' in adb('emu','avd','name')
assert adb('shell','getprop','sys.boot_completed').strip()=='1'
for apk in ('app/build/outputs/apk/debug/app-debug.apk','app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'):
    assert 'Success' in adb('install','-r',apk,timeout=120)
def teste(nome,classe,fase=None):
    args=['shell','am','instrument','-w','-e','class','com.example.ampara.'+classe,'-e','avdIsolado','Ampara_Integrada35']
    if fase:args+=['-e','fase',fase]
    texto=adb(*args,'com.example.ampara.test/androidx.test.runner.AndroidJUnitRunner',timeout=360)
    (root/(nome+'.txt')).write_text(texto)
    print(nome,'OK' if 'OK (' in texto else 'FALHOU',flush=True)
    if 'OK (' not in texto or 'FAILURES!!!' in texto:raise RuntimeError('Instrumentado: '+nome)
teste('01-estrutura-preferencias','AcessibilidadeUiTest')
teste('02-formularios','RedesignFormularioTest')
teste('03-planner','PlannerUiTest')
teste('04-sessao','SegurancaUiTest')
teste('05-cuidador','CuidadorFluxoTest#onboardingCuidadorConfiguracoesRedeERecriacao')
teste('06-processo-preparar','RedesignProcessoTest','preparar')
adb('shell','input','keyevent','HOME');adb('shell','am','kill','com.example.ampara')
teste('07-processo-verificar','RedesignProcessoTest','verificar')
pathlib.Path('docs/capturas-redesign').mkdir(parents=True,exist_ok=True)
adb('pull','/sdcard/Android/data/com.example.ampara/files/redesign/.','docs/capturas-redesign',timeout=120)
print('CONCLUÍDO: 8 casos em 7 invocações; capturas preservadas.',flush=True)
