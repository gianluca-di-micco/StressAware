import json
import re

log_path = r'C:\Users\gianl\.gemini\antigravity\brain\cecf5f1b-bd61-4f75-861b-ac8c8ad8aa48\.system_generated\logs\transcript_full.jsonl'
output_path = r'c:\Users\gianl\Desktop\Gianluca\Università\Terzo anno\Secondo semestre\Sistemi ad agenti\StressAware\Relazione_StressAware_Finale.doc'
phrases_path = r'c:\Users\gianl\Desktop\Gianluca\Università\Terzo anno\Secondo semestre\Sistemi ad agenti\StressAware\phrases_categorized.html'

html_content = ""

with open(log_path, 'r', encoding='utf-8') as f:
    for line in f:
        if 'Relazione_StressAware_Finale.doc' in line and 'Creating new DOC with unambiguous titles' in line:
            data = json.loads(line)
            if 'tool_calls' in data:
                for call in data['tool_calls']:
                    if 'Relazione_StressAware_Finale.doc' in call['args'].get('TargetFile', ''):
                        html_content = call['args'].get('CodeContent', call['args'].get('ReplacementContent', ''))

if not html_content:
    print('Could not find original HTML in transcript.')
else:
    # Now fix the  characters using a smart regex/dictionary approach.
    # The  character is literally '' or '\ufffd'
    html_content = html_content.replace('\ufffd', 'è') # Default to è since it's the most common
    
    # Let's fix specific words where we know the accent
    fixes = {
        'utilitè': 'utilità',
        'perchè': 'perché',
        'poichè': 'poiché',
        'affinchè': 'affinché',
        'caffè': 'caffè',
        'metè': 'metà',
        'piè': 'più',
        'puè': 'può',
        'cosè': 'così',
        'giè': 'già',
        'ciè': 'ciò',
        'perè': 'però',
        'sarè': 'sarà',
        'farè': 'farà',
        'verrè': 'verrà',
        'dovrè': 'dovrà',
        'qualitè': 'qualità',
        'attivitè': 'attività',
        'modalitè': 'modalità',
        'possibilitè': 'possibilità',
        'responsabilitè': 'responsabilità',
        'universitè': 'università',
        'societè': 'società',
        'comunitè': 'comunità',
        'realtè': 'realtà',
        'novitè': 'novità',
        'difficoltè': 'difficoltà',
        'proprietè': 'proprietà',
        'opportunitè': 'opportunità',
        'entitè': 'entità',
        'funzionalitè': 'funzionalità',
        'prioritè': 'priorità',
        'necessitè': 'necessità',
        'identitè': 'identità',
        'capacitè': 'capacità',
        'soliditè': 'solidità',
        'scalabilitè': 'scalabilità',
        'asincronicitè': 'asincronicità',
        'reperibilitè': 'reperibilità',
        'estensibilitè': 'estensibilità'
    }
    
    for bad, good in fixes.items():
        html_content = html_content.replace(bad, good)
        html_content = html_content.replace(bad.capitalize(), good.capitalize())
        
    # Read the categorized phrases
    with open(phrases_path, 'r', encoding='utf-8') as f:
        phrases_html = f.read()
        
    # Inject phrases
    target = '<h2>9. Conclusioni e Sviluppi Futuri</h2>'
    if target in html_content:
        html_content = html_content.replace(target, phrases_html + '\n\n' + target)
        
    # Add meta charset
    if '<head>' in html_content:
        html_content = html_content.replace('<head>', '<head>\n<meta charset="utf-8">')
        
    with open(output_path, 'w', encoding='utf-8') as f:
        f.write(html_content)
        
    print('Document successfully recovered and injected!')

