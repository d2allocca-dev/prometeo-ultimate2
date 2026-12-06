# Biblioteca di conoscenza PROMETEO

I download sono espliciti, limitati al Wi-Fi e salvati nell'area privata dell'app. Ogni file viene verificato tramite dimensione e hash prima di essere considerato valido.

## Risorse selezionate

| Risorsa | Uso | Dimensione indicativa | Licenza |
|---|---|---:|---|
| Qwen2.5-0.5B-Instruct GGUF Q4_K_M | Modello linguistico locale iniziale | 491 MB | Apache 2.0 |
| Lista italiana 60.000 parole | Controllo lessicale e suggerimenti | 566 KB | MIT del repository |
| Dump Wikipedia italiano | Corpus enciclopedico da consultare offline | Molto grande, variabile | CC BY-SA / GFDL secondo i termini Wikimedia |

### Modello Qwen
Repository ufficiale: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF

File fissato al commit `6dd44a1fb35d11b5d1b28902876ce3cc9e882d0e`:
`qwen2.5-0.5b-instruct-q4_k_m.gguf`

SHA-256 atteso:
`74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db`

Il modello è Apache 2.0. La presenza del file sul dispositivo non equivale all'attivazione del modello: resta da integrare e testare il runtime llama.cpp Android, il template di chat, i limiti RAM/CPU e la gestione termica. Non si deve dichiarare attiva l'AI locale finché il runtime non supera test reali.

### Lessico italiano
Repository: https://github.com/napolux/paroleitaliane

File: `paroleitaliane/60000_parole_italiane.txt`, fissato al commit `2951524b6d5b67986f542937cef16a54af63ff84`.

Git blob SHA-1 atteso:
`749d665468746bca5fff3e3a650f04f010c31fcf`

Il repository dichiara licenza MIT, ma avverte che la provenienza di alcune liste è variabile/non documentata. Perciò il file è trattato come supporto lessicale comunitario, non come dizionario normativo o fonte enciclopedica autorevole. Il controllo parola nella chat verifica la presenza/prefisso, non fornisce definizioni.

### Enciclopedia
Catalogo ufficiale dei dump: https://dumps.wikimedia.org/backup-index.html

I dump possono occupare molti gigabyte. L'app apre il catalogo ufficiale per consentire una scelta consapevole, invece di scaricare automaticamente un archivio enorme. Rispettare attribuzione, licenza e condizioni di riutilizzo indicate da Wikimedia.

## Ordine consigliato
1. Scaricare prima il lessico italiano (meno di 1 MB).
2. Scaricare il modello Qwen solo con spazio libero sufficiente (almeno 1,5 GB consigliati per file e margine di elaborazione).
3. Scegliere un dump enciclopedico solo dopo aver verificato dimensione, spazio, rete e licenza.
4. Integrare successivamente il runtime LLM e un motore di ricerca indicizzato per i testi enciclopedici.

Nessun file viene scaricato al primo avvio. L'utente deve confermare la coda e può interrompere i download dal gestore download Android.
