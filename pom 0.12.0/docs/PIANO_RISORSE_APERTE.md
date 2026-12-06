# Biblioteca di conoscenza PROMETEO

I download sono espliciti, limitati al Wi-Fi e salvati nell'area privata dell'app. Ogni file viene verificato tramite dimensione e hash prima di essere considerato valido.

## Risorse selezionate

| Risorsa | Uso | Dimensione indicativa | Licenza |
|---|---|---:|---|
| Qwen2.5-0.5B-Instruct GGUF Q4_K_M | Modello linguistico locale iniziale | 491 MB | Apache 2.0 |
| Lessico Morph-it! derivato | Forme italiane e controllo lessicale | 4,66 MB | CC BY-SA 2.0 / LGPL |
| Estratto Wiktionary italiano | Definizioni, forme e dati lessicali strutturati | 39,9 MB | CC BY-SA 4.0 |
| Dump Wikipedia italiano | Corpus enciclopedico da consultare offline | Molto grande, variabile | CC BY-SA / GFDL secondo i termini Wikimedia |

### Modello Qwen
Repository ufficiale: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF

File fissato al commit `6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e`:
`qwen2.5-0.5b-instruct-q4_k_m.gguf`

SHA-256 atteso:
`74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db`

Il modello è Apache 2.0. La presenza del file sul dispositivo non equivale all'attivazione del modello: resta da integrare e testare il runtime llama.cpp Android, il template di chat, i limiti RAM/CPU e la gestione termica. Non si deve dichiarare attiva l'AI locale finché il runtime non supera test reali.

### Lessico Morph-it!
La risorsa scaricata è `italian_it_it_morphit.txt`, derivata da Morph-it! 0.4.8, lessico morfologico sviluppato da Marco Baroni ed Eros Zanchetta presso l'Università di Bologna. La lista elaborata contiene circa 393.253 forme, incluse molte varianti flesse.

Repository della derivazione: https://github.com/FredrikBorgstrom/dict-it-it

File fissato al commit `e276fa3d2b4dc2b994e7862476bb7b403e33ec49`, dimensione 4.660.414 byte.
Git blob SHA-1 atteso:
`5d34e06b5764c3b2423b2e6cde45907a93beaf6c`

Attribuzione: Morph-it! di Marco Baroni ed Eros Zanchetta, University of Bologna, SLI-IACOBUCCI Lab; Baroni & Zanchetta (2008), *Morph-it! A free corpus-based morphological resource for the Italian language*. La risorsa derivata è dual-licensed CC BY-SA 2.0 e LGPL; mantenere l'attribuzione e rispettare gli obblighi della licenza scelta. La lista è un lessico morfologico, non un dizionario di definizioni o sinonimi. La lista elaborata normalizza le vocali accentate e privilegia forme alfabetiche.

La ricerca in chat controlla la presenza/prefisso di una forma lessicale e normalizza gli accenti; non genera definizioni semantiche.

### Dizionario Wiktionary con definizioni
Repository: https://github.com/povlabs/lexema-data

File `source/it-extract.jsonl.gz`, fissato al commit `383118f64825ca1b5931df017929abb62b64bee4`, 39.890.237 byte.

SHA-256 atteso: `0c432803c672aceccd48787eb64807c5366fdbd6796715c9a99e31c0024d5dcf`.

L'archivio contiene circa 541.247 parole distinte e dati derivati dal Wiktionary italiano tramite Kaikki/Wiktextract. È CC BY-SA 4.0, da attribuire a Wiktionary contributors e Kaikki.org. Viene scaricato come archivio compresso; il parser, l'indicizzazione locale e la ricerca delle definizioni nella chat sono una fase successiva e non sono ancora attivi.

### Enciclopedia
Catalogo ufficiale dei dump: https://dumps.wikimedia.org/backup-index.html

I dump possono occupare molti gigabyte. L'app apre il catalogo ufficiale per consentire una scelta consapevole, invece di scaricare automaticamente un archivio enorme. Rispettare attribuzione, licenza e condizioni di riutilizzo indicate da Wikimedia.

## Ordine consigliato
1. Scaricare prima il lessico Morph-it! (circa 4,66 MB).
2. Scaricare il modello Qwen solo con spazio libero sufficiente (almeno 1,5 GB consigliati per file e margine di elaborazione).
3. Scegliere un dump enciclopedico solo dopo aver verificato dimensione, spazio, rete e licenza.
4. Integrare successivamente il runtime LLM e un motore di ricerca indicizzato per i testi enciclopedici.

Nessun file viene scaricato al primo avvio. L'utente deve confermare la coda e può interrompere i download dal gestore download Android.
