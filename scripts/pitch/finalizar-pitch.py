#!/usr/bin/env python3
"""Versões para edição: cortes de espera inicial, CFR e pausa no último quadro real.
Não cria telas, transições, áudio ou operações fictícias.
"""
import hashlib,json,pathlib,re,subprocess
from PIL import Image,ImageDraw

BASE=pathlib.Path('.gradle/pitch');OUT=pathlib.Path('videos/pitch-ampara')
FF=next(pathlib.Path('.gradle/pitch-tools/lib/imageio_ffmpeg/binaries').glob('ffmpeg-linux*'))
PRINCIPAL=pathlib.Path(json.loads((BASE/'run-principal.json').read_text())['brutos'])
RETOMADA=pathlib.Path(json.loads((BASE/'run.json').read_text())['brutos'])
PLAN=[('01-home',.2,1.2),('02-criar-lembrete',.2,1.7),('03-historico',.1,2),
      ('04-configuracoes',.2,.8),('05-acessibilidade',.2,1),('05b-contraste-tema',.2,1),
      ('06-sair-da-conta',0,2.8),('07-cadastro',.8,1.2),('08-onboarding',.8,1.2)]
def executar(args):
    return subprocess.run([str(FF),*args],capture_output=True,text=True)
def probe(p):
    s=executar(['-hide_banner','-i',str(p)]).stderr
    d=re.search(r'Duration: (\d+):(\d+):(\d+\.\d+)',s)
    if not d:raise RuntimeError('MP4 sem duração: '+str(p))
    duration=int(d[1])*3600+int(d[2])*60+float(d[3])
    return {'duracao_s':duration,'resolucao':'720x1280','audio':bool(re.search(r'Stream.*Audio:',s))}
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()

manifest={'metodo':'adb shell screenrecord; MainActivity real; sem áudio',
    'edicao':'Corte inicial e pausa final no último quadro realmente capturado; sem mudança de velocidade das interações.',
    'clipes':[]}
for nome,corte,pausa in PLAN:
    bruto=(RETOMADA if nome=='04-configuracoes' else PRINCIPAL)/(nome+'.mp4')
    destino=OUT/(nome+'.mp4')
    p=executar(['-v','error','-ss',str(corte),'-i',str(bruto),'-vf',f'fps=30,tpad=stop_mode=clone:stop_duration={pausa},setsar=1',
        '-c:v','libx264','-preset','medium','-crf','18','-threads','2','-pix_fmt','yuv420p','-an','-map_metadata','-1',
        '-movflags','+faststart','-y',str(destino)])
    if p.returncode:raise RuntimeError(p.stderr)
    # Decodificação integral independente do resultado dos testes UI.
    check=executar(['-v','error','-i',str(destino),'-f','null','-'])
    if check.returncode or check.stderr.strip():raise RuntimeError('Falha de decodificação: '+nome)
    info=probe(destino);assert not info['audio']
    info.update({'arquivo':destino.name,'bruto':str(bruto.relative_to(OUT)),'corte_inicial_s':corte,
        'pausa_final_s':pausa,'sha256':sha(destino),'bruto_sha256':sha(bruto),'decodificacao_integral':'aprovada'})
    frames=[]
    for n,fracao in enumerate([.04,.25,.5,.75,.96]):
        frame=BASE/'revisao'/(nome+f'-final-{n}.jpg')
        extrair=executar(['-v','error','-ss',str(info['duracao_s']*fracao),'-i',str(destino),'-frames:v','1',
            '-vf','scale=270:-2','-y',str(frame)])
        if extrair.returncode:raise RuntimeError('Falha ao extrair quadro.')
        frames.append(frame)
    info['amostras_distintas']=len({sha(f) for f in frames});assert info['amostras_distintas']>=2
    manifest['clipes'].append(info);print(destino.name,info['duracao_s'],'s',flush=True)

# Prévia opcional: apenas concatenação, sem música/narração/efeitos.
lista=OUT/'ordem-previa.txt'
lista.write_text(''.join("file '"+x['arquivo']+"'\n" for x in manifest['clipes']))
p=executar(['-v','error','-f','concat','-safe','0','-i',str(lista),'-c','copy','-an','-movflags','+faststart','-y',str(OUT/'previa.mp4')])
if p.returncode:raise RuntimeError(p.stderr)
manifest['previa']=probe(OUT/'previa.mp4');manifest['previa']['sha256']=sha(OUT/'previa.mp4')
manifest['ffmpeg']='7.0.2 (imageio-ffmpeg 0.6.0, instalação isolada)'
(OUT/'manifesto.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n')

sheet=Image.new('RGB',(270*5,520*len(PLAN)),'#dce6ec');draw=ImageDraw.Draw(sheet)
for row,(nome,_,_) in enumerate(PLAN):
    for n in range(5):sheet.paste(Image.open(BASE/'revisao'/(nome+f'-final-{n}.jpg')),(270*n,520*row+30))
    draw.text((8,520*row+6),nome,fill='black')
sheet.save(BASE/'revisao'/'contato-finais.jpg')
print('Finalização e decodificação concluídas.',flush=True)
