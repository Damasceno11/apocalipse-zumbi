
# 🧟‍♂️ Apocalipse Zumbi

## 🎮 Descrição

**Apocalipse Zumbi** é um jogo de sobrevivência pós-apocalíptico, desenvolvido em **Java** com **Swing**, onde você enfrenta hordas de zumbis, explora ambientes perigosos 🏚️🌲, coleta armas 🗡️, itens e toma decisões estratégicas que afetam sua sobrevivência.

O projeto é organizado com **POO** e arquitetura **MVC**, garantindo modularidade, manutenção fácil e evolução do jogo.

---

## 📂 Estrutura do Projeto

```
apocalipse-zumbi/
├─ src/
│  ├─ model/        # Classes de dados e lógica do jogo
│  │   ├─ Jogador.java
│  │   ├─ Zumbi.java
│  │   ├─ Arma.java
│  │   ├─ Item.java
│  │   └─ SistemaCombate.java
│  ├─ view/         # Interfaces gráficas em Swing
│  │   ├─ TelaPrincipal.java
│  │   ├─ TelaCombate.java
│  │   └─ TelaInventario.java
│  ├─ controller/   # Regras de negócio e controle do fluxo
│  │   └─ JogoController.java
│  └─ main/         # Inicialização do jogo
│      └─ Main.java
├─ resources/       # Imagens, sons e ícones do jogo
└─ README.md
```

---

## ⚡ Funcionalidades Avançadas

* Sistema de combate **por turnos**, com chance de acerto crítico e defesa ⚔️
* Inventário dinâmico com gerenciamento de armas e itens 🛡️
* Evolução de personagem e níveis de experiência 🆙
* Decisões estratégicas que alteram o fluxo do jogo 📜
* Interface interativa **Java Swing** com botões, diálogos e menus visuais 🎨

---

## 💻 Trechos de Códigos

**1️⃣ Sistema de combate com críticos e defesa (`SistemaCombate.java`):**

```java
public class SistemaCombate {

    public void atacar(Jogador jogador, Zumbi zumbi) {
        int danoBase = jogador.getArma().getDano();
        boolean critico = Math.random() < 0.2; // 20% chance crítico
        int danoFinal = critico ? danoBase * 2 : danoBase;

        // Zumbi pode defender
        danoFinal -= zumbi.getDefesa();
        danoFinal = Math.max(danoFinal, 0);

        zumbi.receberDano(danoFinal);

        System.out.println("Você causou " + danoFinal + " de dano " + (critico ? "(Crítico!)" : "") + " no zumbi!");
    }

    public boolean estaVivo(Zumbi zumbi) {
        return zumbi.getVida() > 0;
    }
}
```

**2️⃣ Gerenciamento de Inventário (`Jogador.java`):**

```java
public class Jogador {
    private String nome;
    private int vida;
    private ArrayList<Item> inventario;
    private Arma arma;

    public Jogador(String nome) {
        this.nome = nome;
        this.vida = 100;
        this.inventario = new ArrayList<>();
        this.arma = new Arma("Faca", 10);
    }

    public void adicionarItem(Item item) {
        inventario.add(item);
        System.out.println(item.getNome() + " adicionado ao inventário!");
    }

    public void usarItem(String nomeItem) {
        for(Item item : inventario) {
            if(item.getNome().equalsIgnoreCase(nomeItem)) {
                item.acionar(this);
                inventario.remove(item);
                break;
            }
        }
    }
}
```

**3️⃣ Tela de Combate em Swing (`TelaCombate.java`):**

---

<img width="624" height="420" alt="Captura de tela 2025-08-30 223257" src="https://github.com/user-attachments/assets/6595c7db-3c39-4070-a9a8-d4bd2b94ce01" />

---

<img width="697" height="600" alt="Captura de tela 2025-08-30 223306" src="https://github.com/user-attachments/assets/55b67878-ee63-4246-86b1-555484b1b2a7" />

---

<img width="1002" height="707" alt="Captura de tela 2025-08-30 223315" src="https://github.com/user-attachments/assets/272848e9-aea2-4064-a5a0-e585a2f48e15" />


```java
public class TelaCombate extends JFrame {
    private JButton atacarBtn, defenderBtn;
    private JLabel statusLabel;

    public TelaCombate(Jogador jogador, Zumbi zumbi) {
        setTitle("Combate Zumbi");
        setSize(600, 400);
        setLayout(new BorderLayout());

        statusLabel = new JLabel("Escolha sua ação!");
        add(statusLabel, BorderLayout.NORTH);

        JPanel botoesPanel = new JPanel();
        atacarBtn = new JButton("Atacar");
        defenderBtn = new JButton("Defender");

        atacarBtn.addActionListener(e -> {
            SistemaCombate combate = new SistemaCombate();
            combate.atacar(jogador, zumbi);
            statusLabel.setText("Zumbi restante: " + zumbi.getVida() + " HP");
        });

        defenderBtn.addActionListener(e -> statusLabel.setText("Você defendeu o próximo ataque!"));

        botoesPanel.add(atacarBtn);
        botoesPanel.add(defenderBtn);
        add(botoesPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
```

**4️⃣ Controlador do Jogo (`JogoController.java`):**

```java
public class JogoController {
    private Jogador jogador;

    public JogoController(Jogador jogador) {
        this.jogador = jogador;
    }

    public void explorarLocal(Local local) {
        System.out.println("Explorando: " + local.getNome());
        if(local.temZumbi()) {
            Zumbi zumbi = local.spawnZumbi();
            TelaCombate tela = new TelaCombate(jogador, zumbi);
        }
    }
}
```

---

## 🛠 Tecnologias

* **Java 17+**
* **Java Swing** para GUI
* **POO e MVC**
* **Coleções Java (`ArrayList`, `HashMap`)**
* Sistema modular de classes para fácil manutenção e expansão

---

## 🚀 Como Executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/Damasceno11/apocalipse-zumbi.git
   ```
2. Abra o projeto em sua IDE (IntelliJ, Eclipse, VSCode com plugin Java)
3. Compile e execute `Main.java`
4. Sobreviva aos zumbis e explore o mundo! 🧟‍♂️

---

## 👤 Autor

**Pedro Paulo Damasceno Muniz**

* Estudante de Análise e Desenvolvimento de Sistemas – Uniasselvi – Blumenau
* Participante do treinamento intensivo +Devs2Blu – Blumenau
* GitHub: [https://github.com/Damasceno11](https://github.com/Damasceno11)

---

