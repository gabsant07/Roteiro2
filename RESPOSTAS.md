# RESPOSTAS — Laboratório de Revisão de Redes de Computadores

**Disciplina:** Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas
**Unidade:** U0 — Nivelamento de Redes de Computadores e Sistemas Operacionais
**Aluno(a):** Gabriel Santiago · **Matrícula:763343 · 

> **Declaração de uso de IA:** conforme a nota de transparência do roteiro, declaro que utilizei o Claude (Anthropic) como apoio na redação e revisão do código e destas respostas. Revisei cada trecho entregue, entendo o funcionamento de todos os programas e sou capaz de explicar e defender qualquer parte deles.

---

## Parte A — TCP

### 1. O que acontece se você iniciar o cliente antes do servidor? Por que isso ocorre, considerando o funcionamento do TCP?

O cliente falha **imediatamente**, antes de conseguir digitar qualquer mensagem:

- Java: `java.net.ConnectException: Connection refused`
- Python: `ConnectionRefusedError: [Errno 61] Connection refused` (no Windows, `[WinError 10061]`)

Isso acontece porque o TCP é **orientado a conexão**: tanto o construtor `new Socket(host, porta)` quanto o `cliente.connect((HOST, PORTA))` não enviam dados — eles disparam o *handshake de três vias*. O cliente manda um segmento `SYN` para a porta de destino e, como não existe nenhum processo com `bind()` + `listen()` naquela porta, a pilha TCP da máquina de destino responde com um segmento `RST` (reset), e a chamada falha na hora.

O ponto conceitual é que **não existe fila onde a mensagem fique esperando o servidor subir**. Em TCP, ou o canal é estabelecido antes de qualquer dado trafegar, ou não há comunicação nenhuma.

Vale registrar o comportamento simétrico, observado durante os testes: quando outro processo já ocupa a porta, é o **servidor** que falha, com `java.net.BindException: Address already in use` — porque apenas um processo pode escutar em uma dada porta ao mesmo tempo.

### 2. O TCP garante que as mensagens cheguem na ordem em que foram enviadas. Qual mecanismo do protocolo é responsável por isso?

Os **números de sequência** (*sequence numbers*), combinados com **confirmações (ACKs)** e um **buffer de reordenação** no receptor.

Cada segmento TCP carrega no cabeçalho o número de sequência do primeiro byte que ele transporta. Com isso, o receptor consegue:

1. **Reordenar** segmentos que chegaram fora de ordem (a camada IP não garante ordem — cada pacote pode pegar uma rota diferente), remontando o fluxo antes de entregar à aplicação;
2. **Descartar duplicatas**, identificadas por já terem número de sequência conhecido;
3. **Sinalizar o que já recebeu**, através de ACKs cumulativos — e o emissor **retransmite** o que não for confirmado dentro do tempo esperado (timeout ou ACKs duplicados).

Na prática do nosso código, é por isso que o `entrada.readLine()` (Java) e o `arquivo.readline()` (Python) podem simplesmente ler linha a linha: eles enxergam um fluxo **já ordenado e sem furos**. Toda a complexidade de reordenação e retransmissão acontece na camada de transporte, invisível para a aplicação.

### 3. O que aconteceria se dois clientes tentassem se conectar ao mesmo tempo? O código atual suporta isso?

**Não suporta.** A razão está visível no código: `servidor.accept()` (Java) e `servidor.accept()` (Python) são chamados **uma única vez, fora de qualquer laço**. O `while` que existe está *dentro* da conexão já aceita e só trata as mensagens daquele cliente.

O que acontece na prática com um segundo cliente:

1. O primeiro cliente é aceito e conversa normalmente.
2. O segundo cliente **consegue completar o handshake** — quem faz isso é o sistema operacional, que coloca a conexão na *fila de espera* (backlog, definida pelo `listen(1)`). Por isso o segundo cliente **não** recebe "connection refused"; ele simplesmente fica travado, sem nunca receber resposta, porque a aplicação nunca chama `accept()` de novo para retirá-lo da fila.
3. Quando o primeiro cliente envia `sair`, o servidor sai do laço, fecha tudo e **encerra o processo** — o segundo cliente é derrubado sem jamais ter sido atendido.

Para suportar múltiplos clientes seriam necessárias duas mudanças: envolver o `accept()` em um laço infinito, e delegar cada conexão aceita a uma **thread** separada (`new Thread(...)` em Java, `threading.Thread` em Python) ou a uma tarefa assíncrona — de modo que o laço principal volte imediatamente a aceitar novas conexões em vez de ficar preso conversando com um cliente só.

---

## Parte B — UDP

### 1. O que aconteceu quando você enviou uma mensagem com o servidor desligado? Compare com o TCP.

O envio **não deu erro nenhum**. O `socket.send(pacote)` (Java) e o `cliente.sendto(...)` (Python) retornaram normalmente, como se tudo estivesse certo. O programa só parou depois, travado no `socket.receive(resposta)` / `cliente.recvfrom(1024)`, esperando indefinidamente uma resposta que nunca chega.

> _Nota: o comportamento exato do passo seguinte varia com o sistema operacional. Em `localhost`, o SO costuma devolver um ICMP "Port Unreachable"; no **Windows**, isso frequentemente faz o `recvfrom` seguinte estourar com `ConnectionResetError: [WinError 10054]` em vez de travar. **Descreva aqui o que você realmente observou no seu teste** — as duas observações são válidas e ilustram o mesmo ponto._

A diferença em relação ao TCP é o **momento em que o problema aparece**:

| | TCP | UDP |
|---|---|---|
| Servidor desligado | Falha no `connect()`, **antes** de enviar dados | O `sendto()` "funciona"; o problema só aparece (ou nem aparece) depois |
| Quem detecta | O próprio protocolo, no handshake | A aplicação, por timeout ou pela ausência de resposta |

Isso é exatamente o significado de **"sem conexão"**: em UDP não existe handshake, não existe estado compartilhado entre as duas pontas, não existe nenhum momento em que o cliente pergunte "tem alguém aí?". O datagrama é entregue à pilha de rede do sistema operacional e sai — se há alguém escutando do outro lado é irrelevante para o protocolo. Detectar a falha vira responsabilidade da **aplicação** (por exemplo, configurando um timeout de recepção com `socket.setSoTimeout()` ou `sock.settimeout()`).

### 2. Cite dois exemplos de aplicações reais que usam UDP e explique por que a confiabilidade do TCP não é essencial (ou até atrapalharia).

**a) Streaming de áudio e vídeo em tempo real (VoIP, videochamada, transmissão ao vivo).**
Aqui a retransmissão do TCP seria **contraproducente**. Se um quadro de vídeo de 40 ms se perde, o tempo de detectar a perda e retransmitir é maior do que a relevância daquele quadro — quando a cópia chegasse, o momento dela já teria passado. Pior: o TCP entrega em ordem, então um segmento perdido **segura todos os que vieram depois** (*head-of-line blocking*), transformando uma falha momentânea de áudio em um congelamento da chamada inteira. Com UDP, o quadro perdido simplesmente vira um chiado ou um artefato de imagem, e a transmissão continua fluindo. Velocidade e continuidade valem mais que integridade — exatamente o que o slide do UDP afirma.

**b) DNS (resolução de nomes).**
Uma consulta DNS e sua resposta cabem, tipicamente, em **um único datagrama pequeno**. Usar TCP significaria gastar três pacotes só de handshake, mais o encerramento, para trocar dois pacotes de dados — mais que triplicando a latência de uma operação que acontece antes de *qualquer* acesso à web. Como a operação é idempotente e barata, a estratégia de confiabilidade fica na aplicação e é trivial: se a resposta não vier em alguns milissegundos, **pergunta de novo** (eventualmente a outro servidor). É mais barato repetir do que manter conexão.

*(Um terceiro exemplo clássico seria jogos online multiplayer: a posição de um jogador é sobrescrita pelo próximo pacote, então reenviar uma posição desatualizada não tem valor algum.)*

### 3. O servidor UDP não mantém registro de "quem está conectado". Isso seria possível de implementar? O que mudaria na arquitetura?

**Sim, é possível — mas passa a ser responsabilidade da aplicação, e não do protocolo.** A matéria-prima já existe no código: tanto o `pacoteRecebido.getAddress()` + `getPort()` (Java) quanto o `endereco_cliente` devolvido por `recvfrom` (Python) identificam unicamente a origem de cada datagrama. Bastaria guardar esses pares (IP, porta) em um `Set`/dicionário.

O que mudaria na arquitetura:

1. **Mensagens de controle na aplicação.** Seria preciso inventar um "protocolo" próprio em cima do UDP, com mensagens do tipo `ENTRAR` e `SAIR`, já que o UDP não tem equivalente ao `accept()` nem ao `FIN` do TCP.
2. **Timeout e heartbeat.** Este é o ponto crítico: em UDP, um cliente que fecha o terminal, cai a rede ou trava **nunca avisa** — e o servidor jamais é notificado. Sem um mecanismo de expiração, a lista de "conectados" acumularia fantasmas indefinidamente. A solução usual é exigir uma mensagem periódica de "estou vivo" (*keep-alive*) e remover quem ficar em silêncio por mais de N segundos.
3. **Estado a gerenciar.** O servidor deixa de ser *stateless* (hoje ele trata cada datagrama isoladamente e nem lembra do anterior) e passa a ter memória, com todos os problemas que vêm junto: concorrência no acesso à lista, consumo de memória, limpeza.

Em resumo: seria **reimplementar na aplicação, de forma manual e imperfeita, parte do que o TCP já oferece pronto**. É um trade-off legítimo — vale a pena quando se quer o baixo overhead do UDP mas se precisa de alguma noção de sessão, que é o caminho seguido por protocolos como o QUIC.

---

## Parte C — Multicast

### 1. Qual é a diferença fundamental entre unicast repetido 3 vezes e um único envio multicast, em termos de tráfego de rede?

No **unicast repetido**, o emissor gera 3 pacotes distintos, cada um endereçado a um destinatário, e **os 3 atravessam o enlace de saída do emissor**. O tráfego cresce **linearmente com o número de destinatários**: 100 alunos significam 100 cópias saindo da mesma placa de rede, todas com conteúdo idêntico.

No **multicast**, o emissor envia **uma única cópia**, endereçada ao grupo (`230.0.0.1`). A replicação não é feita pelo emissor, e sim pela **infraestrutura de rede** (switches e roteadores), e acontece **o mais tarde possível** — apenas nos pontos em que o caminho até os destinatários se bifurca. Se os 100 alunos estão no mesmo switch, uma cópia sai do emissor e o switch replica localmente.

Além do volume de tráfego, muda também o **acoplamento**: no unicast, o emissor precisa manter e conhecer o endereço de cada destinatário; no multicast, ele conhece apenas o endereço do grupo, e não faz ideia de quantos (ou se algum) estão ouvindo.

Isso é diretamente observável no nosso código: o `ServidorMulticast` chama `socket.send(pacote)` **uma única vez por aviso**, dentro de um laço que roda 5 vezes (uma por aviso, não uma por cliente) — e ainda assim os **dois** clientes imprimem as cinco mensagens.

### 2. O que é o TTL configurado no socket multicast e por que ele é importante para controlar o alcance dos pacotes?

O **TTL (*time-to-live*)** é um campo de 8 bits do cabeçalho IP que funciona como um **contador de saltos**: cada roteador que encaminha o pacote **decrementa o TTL em 1** e, quando ele chega a zero, o pacote é **descartado** em vez de encaminhado.

No nosso código ele aparece explicitamente nas duas linguagens:

- Java: `socket.setTimeToLive(2)` no `ServidorMulticast`
- Python: `sock.setsockopt(socket.IPPROTO_IP, socket.IP_MULTICAST_TTL, 2)`

Em multicast, o TTL deixa de ser só uma proteção contra loops e vira o **raio de alcance** do envio, uma espécie de controle de volume geográfico:

| TTL | Alcance |
|---|---|
| 0 | Não sai da própria máquina |
| 1 | Apenas a sub-rede local (não passa por nenhum roteador) |
| 2 (nosso caso) | Permite atravessar um roteador |
| 32 / 64 / 128+ | Escopo de site, região, continente (convenção histórica) |

Isso importa porque **tráfego multicast é replicado pela rede**. Sem esse limite, um aviso destinado a uma sala de aula poderia se propagar por toda a rede da instituição — ou vazar para fora dela — consumindo banda em segmentos onde não existe nenhum interessado. O TTL é, portanto, o mecanismo que impede que um envio barato para o emissor se torne caro para a rede inteira. É também a garantia contra pacotes circulando eternamente em um loop de roteamento.

### 3. Se um cliente ficar temporariamente offline e voltar depois, ele recebe os avisos que perdeu? Por quê?

**Não recebe nada do que perdeu.** Ao voltar, ele só passa a receber os avisos enviados **a partir do momento em que reentrou no grupo**.

Há duas razões, e ambas são estruturais:

1. **Multicast aqui roda sobre UDP** — sem buffer, sem numeração de sequência, sem retransmissão e sem confirmação. Não existe nenhum lugar onde as mensagens perdidas pudessem estar guardadas esperando para serem reentregues.
2. **O emissor não sabe quem são os destinatários.** Ele endereça o grupo, não pessoas. Não existe lista de membros do lado do emissor — logo, ele não teria como saber que alguém ficou offline, muito menos o que aquele alguém perdeu. Enquanto o cliente não estiver inscrito (`joinGroup` / `IP_ADD_MEMBERSHIP`), os pacotes daquele grupo sequer são entregues à sua interface de rede: são descartados antes de chegar à aplicação.

Isso é a marca da comunicação em grupo **sem estado**: quem chega depois começa do "agora", como quem entra atrasado numa transmissão ao vivo de rádio. É fácil de comprovar no laboratório — se você subir o emissor antes dos clientes, eles não recebem os avisos já enviados, e é justamente por isso que o roteiro manda **subir os clientes primeiro**.

Para ter histórico seria preciso ou um **multicast confiável** (protocolos que acrescentam numeração, ACKs negativos e retransmissão por cima do IP multicast), ou um **intermediário que armazene as mensagens** — exatamente o papel que o servidor da Parte D exerce, já que lá o servidor conhece individualmente cada conectado.

---

## Parte D — WebSocket

### 1. O que exatamente "muda" na conexão depois que o handshake `Upgrade: websocket` é concluído?

Muda o **protocolo de aplicação falado sobre a mesma conexão TCP** — a conexão TCP em si não é reaberta nem substituída.

O handshake funciona assim: o cliente envia uma requisição HTTP comum, com os cabeçalhos `Upgrade: websocket`, `Connection: Upgrade` e um `Sec-WebSocket-Key` aleatório. O servidor responde com o status **`101 Switching Protocols`** e um `Sec-WebSocket-Accept` derivado daquela chave (prova de que ele realmente entende WebSocket, e não é um servidor HTTP qualquer respondendo por acaso).

A partir desse `101`, três coisas mudam:

1. **Acaba o modelo requisição/resposta.** No HTTP tradicional, o servidor só fala quando perguntado. Depois do upgrade, a conexão é **full-duplex**: as duas pontas podem enviar a qualquer momento, sem convite. É exatamente isso que permite ao nosso `MuralServidor` chamar `cliente.send(avisoFormatado)` para clientes que não pediram nada — inclusive a mensagem de boas-vindas no `onOpen`, enviada antes de o cliente falar qualquer coisa.
2. **Acaba o overhead de cabeçalhos por mensagem.** Não se envia mais uma pilha de headers HTTP a cada troca; os dados passam a trafegar em **frames** WebSocket, cujo cabeçalho tem apenas 2 a 14 bytes.
3. **A conexão passa a ser persistente e com estado.** Ela permanece aberta indefinidamente, e cada ponta mantém a identidade da outra — no nosso código, isso aparece como o objeto `WebSocket conexao` (Java) e o `websocket` guardado em `clientes_conectados` (Python).

### 2. Compare o mural via WebSocket com o aviso via Multicast: qual a diferença na forma como cada um descobre e alcança os destinatários?

A diferença está em **onde mora o conhecimento sobre quem são os destinatários**.

| | Multicast (Parte C) | WebSocket (Parte D) |
|---|---|---|
| Quem conhece os destinatários | **Ninguém no emissor.** Ele endereça o grupo | **O servidor.** Mantém a lista de conexões abertas |
| Como o destinatário entra | Ele mesmo se inscreve: `joinGroup` / `IP_ADD_MEMBERSHIP` | Ele abre uma conexão TCP e o servidor a registra |
| Onde ocorre a replicação | Na **rede** (switches/roteadores) | Na **aplicação** (laço `for` no servidor) |
| Pacotes que saem do emissor | **1**, independente do número de ouvintes | **N**, um por cliente conectado |
| Camada onde a "assinatura" vive | Rede (IP/IGMP) | Aplicação |

No multicast, o emissor é deliberadamente ignorante: envia um datagrama para `230.0.0.1` e a rede resolve o resto. No WebSocket, o servidor é o ponto central que sabe de tudo — e o "broadcast" é uma ilusão construída na aplicação, visível literalmente no código: `for (WebSocket cliente : getConnections()) cliente.send(...)` em Java, `websockets.broadcast(clientes_conectados, aviso)` em Python. São **N envios individuais**, um por conexão.

As consequências práticas são opostas e complementares:

- **Multicast** é muito mais econômico em banda, mas só funciona dentro de redes que permitem esse tráfego — travou em Wi-Fi corporativa, VPN, Docker e não atravessa a internet pública. Não oferece garantia alguma de entrega, e o emissor não sabe se alguém ouviu.
- **WebSocket** consome mais banda (N cópias), mas funciona pela internet, atravessa NAT e firewalls (porque é HTTP/TCP nas portas usuais), entrega de forma confiável e ordenada, e **sabe quem está conectado** — tanto que nossos servidores conseguem imprimir o total de alunos conectados a cada entrada e saída.

### 3. Por que o WebSocket é mais adequado que TCP "cru" para o mural em tempo real, se os dois são conexões TCP contínuas?

Porque o TCP entrega um **fluxo contínuo de bytes sem fronteiras de mensagem**, e o WebSocket entrega **mensagens**. Tudo que falta ao TCP cru para virar um mural teria que ser reinventado à mão.

Isso ficou concreto já na Parte A: para saber onde uma mensagem termina, tivemos que inventar um delimitador — o `\n` combinado com `readLine()` / `readline()`. Funciona para texto simples de uma linha e quebra assim que a aplicação precisar de mais: mensagens multilinha, dados binários, mensagens grandes. O WebSocket já traz padronizado:

- **Enquadramento (framing)** — cada frame declara seu tamanho, então a mensagem chega **inteira ou não chega**; nunca "pela metade";
- **Tipos de mensagem** — texto (UTF-8) e binário são distinguidos pelo protocolo;
- **Ping/pong de keep-alive** — detecta conexões mortas, que em TCP cru podem ficar aparentemente abertas por muito tempo;
- **Fechamento limpo** — um *close handshake* com código e motivo, visível no nosso `socket.sendClose(WebSocket.NORMAL_CLOSURE, "Ate mais!")` e no `onClose(...)` que imprime o código recebido.

Há ainda duas vantagens que nada têm a ver com framing, mas decidem a adequação no mundo real:

1. **Atravessa a infraestrutura.** O WebSocket nasce de um handshake HTTP nas portas 80/443, então proxies, firewalls corporativos e NATs o tratam como tráfego web legítimo. Um socket TCP cru numa porta arbitrária como a 5000 é rotineiramente bloqueado — como, aliás, o próprio roteiro alerta quanto ao Firewall do Windows.
2. **É acessível pelo navegador.** Um mural de avisos de verdade seria uma página web, e o JavaScript no navegador **não consegue** abrir um socket TCP cru — mas abre um WebSocket com uma linha (`new WebSocket("ws://...")`). Para este cenário específico, isso sozinho já decide a escolha.
