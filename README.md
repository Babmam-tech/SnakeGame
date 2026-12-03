# Snake i Java Swing - steg för steg

En guide för att bygga spelet Snake i Java med Swing, steg för steg. Varje steg förklarar inte bara *vad* koden gör,
utan också *varför*.

## Förkunskaper

- Grundläggande Java: klasser, metoder, loopar och listor
- IntelliJ med ett Maven-projekt

## Steg 1: Ett fönster med en svart spelplan

Ett spel i Swing består av två olika delar:

| Del      | Vad det är                                   | Jämförelse |
|----------|----------------------------------------------|------------|
| `JFrame` | Själva fönstret, med titelrad och stängknapp | Tavelramen |
| `JPanel` | Ytan inuti fönstret som vi ritar på          | Duken      |

Vi skapar en egen klass, `GamePanel`, som ärver från `JPanel`. Där ska allt som har med spelet att göra ligga.

### GamePanel

```java
import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {

    static final int CELL_SIZE = 25;
    static final int GRID_WIDTH = 20;
    static final int GRID_HEIGHT = 20;

    public GamePanel() {
        setPreferredSize(new Dimension(CELL_SIZE * GRID_WIDTH, CELL_SIZE * GRID_HEIGHT));
        setBackground(Color.BLACK);
    }
}
```

- **`extends JPanel`** - Vår klass *är en* JPanel och ärver allt en ritduk kan göra.
- **Konstanterna** - Spelplanen är ett rutnät med 20 × 20 rutor, där varje ruta är 25 pixlar.
  `static final` betyder att värdena aldrig ändras. Konstanter skrivs med stora bokstäver.
- **`setPreferredSize`** - Planen blir 25 × 20 = 500 pixlar bred och hög.
- **`setBackground`** - gör bakgrunden svart.

> **Varför ett rutnät?** I Snake rör sig ormen inte fritt pixel för pixel, utan en ruta i taget.
> Därför tänker vi i rutor (kolumn och rad) och räknar bara om till pixlar när vi ritar.

### Main

```java
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake");
        frame.add(new GamePanel());
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
```

| Rad                                       | Vad den gör                                                                            |
|-------------------------------------------|----------------------------------------------------------------------------------------|
| `new JFrame("Snake")`                     | Skapar fönstret med titeln "Snake"                                                     |
| `frame.add(new GamePanel());`             | Lägger vår spelplan i fönstret                                                         |
| `frame.pack()`                            | Gör fönstret exakt så stort som spelplanen vill vara (500 × 500)                       |
| `setDefaultCloseOperation(EXIT_ON_CLOSE)` | Programmet avslutas när man stänger fönstret. Annars fortsätter det köra i bakgrunden! |
| `setResizable(false)`                     | Spelaren kan inte ändra storlek på fönstret                                            |
| `setLocationRelativeTo(null)`             | Centrerar fönstret på skärmen                                                          |
| `setVisible(true)`                        | Visar fönstret. Ett fönster är osynligt tills man säger till                           |

### Resultat

Kör `Main`. Du ska få ett svart fönster på 500 × 500 pixlar med titeln "Snake".

![Steg 1](bilder/steg1.png)

## Steg 2: Rita ormens huvud

Nu händer själva ritningen på spelplanen. Till det använder vi metoden
`paintComponent`, som Swing anropar varje gång spelplanen behöver ritas om.

### Huvudets position

Huvudet har en position i rutnätet: en kolumn (`headX`) och en rad (`headY`). Lägg till fälten överst i `GamePanel`,
under konstanterna:

```java
private int headX = 10;
private int headY = 10;
```

Kolumn 10, rad 10 är ungefär mitten av en 20 × 20-plan.

### Rita huvudet

```java

@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    g.setColor(Color.GREEN);
    g.fillRect(headX * CELL_SIZE, headY * CELL_SIZE, CELL_SIZE, CELL_SIZE);
}
```

- **`@Override`** - Vi ersätter JPanels egna `paintComponent` med vår egna version.
- **`Graphics g`** - "penseln" som Swing ger för att rita med.
- **`super.paintComponent(g)`** - låter JPanel rensa planen och ritar den svarta bakgrunden först. Utan den blir gamla
  ritningar kvar på skärmen.
- **`g.setColor(Color.GREEN)`** - väljer färg.
- **`g.fillRect(x, y, bredd, höjd)`** - Ritar en fylld rektangel. Rutnätets position räknas om till pixlar: kolumn 10 ×
  25 = 250 pixlar från vänster.

### Koordinatsystemet

I Swing är **(0, 0) det övre vänstra hörnet**. x växer åt höger och y växer **nedåt**.

> **Se upp för off-by-one!** 20 rutor numreras från 0 till 19, precis som index i en array.
> Det nedre högra hörnet är alltså (19, 19). Med (20, 20) hamnar rutan utanför planen.

### Resultat

En grön ruta mitt på den svarta spelplanen.

![Steg 2](bilder/steg2.png)

## Steg 3: Ormen rör sig av sig själv

Ett spel behöver en **spelloop** som körs om och om igen:
flytta ormen → rita om → vänta lite → upprepa. I Swing använder vi en `Timer` för det, som väcker den varje 150:e
millisekund.

### Lyssna på timern

Ändra klassraden så att `GamePanel` kan ta emot timerns signaler:

```java
public class GamePanel extends JPanel implements ActionListener {
```

`implements ActionListener` är ett **löfte** om att klassen har metoden `actionPerformed`. Timern anropar den metoden
varje gång den "ringer". Lägg till `import java.awt.event.*;` överst.

### Skapa och starta timern

Ett fält bland de andra fälten:

```java
private Timer timer;
```

Och sist i konstruktorn:

```java
timer = new Timer(150, this);
timer.start();
```

- `150` - Timern ringer var 150:e millisekund, ungefär 6-7 gånger per sekund.
- `this` - Timern ska anropa **det här** objektets `actionPerformed`, alltså vår `GamePanel`.

> **Viktigt!** Välj `javax.swing.Timer` om IntelliJ frågar vilken Timer du menar.

### Det som händer varje tick

```java
@Override
public void actionPerformed(ActionEvent e) {
    headX++;
    repaint();
}
```

- `headX++;` - Flyttar huvudet en ruta åt höger.
- `repaint();` - Säger till Swing att rita om planen, alltså anropa `paintComponent` igen.

### Resultat

Den gröna rutan glider åt höger och försvinner utanför kanten efter 10 tick. Väggar kommer i ett senare steg.

![Steg 3](bilder/steg3.gif)

## Steg 4: Styr med piltangenterna

Nu ska ormen kunna byta riktning. Vi sparar riktningen i två fält, som anger **hur mycket huvudet flyttas per tick**:

```java
private int dirX = 1;
private int dirY = 0;
```

| Riktning  | dirX | dirY |
|-----------|------|------|
| Höger →   | 1    | 0    |
| Vänster ← | -1   | 0    |
| Ner ↓     | 0    | 1    |
| Upp ↑     | 0    | -1   |

> Upp är **-1** eftersom y växer **nedåt** i Swing.

### Använd riktningen

I `actionPerformed`, byt ut `headX++` mot:

```java
headX += dirX;
headY += dirY;
```

### Lyssna på tangentbordet

I konstruktorn, före timern:

```java
setFocusable(true);

addKeyListener(new KeyAdapter() {
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            dirX = 1;
            dirY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            dirX = -1;
            dirY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_UP) {
            dirX = 0;
            dirY = -1;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            dirX = 0;
            dirY = 1;
        }
    }
});
```

- **`setFocusable(true)`** - Spelplanen måste ha **fokus** för att ta emot tangenttryck.
- **`KeyAdapter`** - En klass med tomma tangent-metoder. Vi överskriver bara den vi behöver.
- **`e.getKeyCode()`** - Vilken tangent som trycktes. `VK_RIGHT` är högerpilen osv.
- **`else if`** - Bara en tangent kan matcha, så Java slutar leta när den hittar rätt.

### Resultat

Nu kan vi styra den gröna rutan runt planen med piltangenterna.

![Steg 4](bilder/steg4.gif)

## Steg 5: Ormens kropp

Hittills har ormen bara varit en ruta. Men för att göra Snake behöver ormen bestå av **flera** rutor
i rad, så vi behöver en **lista med positioner** istället för `headX` och `headY`.

### Tricket: lägg till fram, ta bort bak

Vi behöver inte flytta varje del av kroppen. Varje tick gör vi bara två saker:

1. **Lägg till ett nytt huvud** längst fram, ett steg i den aktuella riktningen
2. **Ta bort sista delen** längst bak.

```
Före: [H] [K] [K]
Efter:    [H] [K] [K]  
```

Ormen är lika lång, men det ser ut som att den kryper framåt.
Och när den ska växa senare så hoppar vi helt enkelt över att ta bort svansen!

### En position = en Point

Java har en färdig klass för en position med x och y: `java.awt.Point`.

```java
Point p = new Point(10, 10);
p.x // 10
p.y // 10
```

### Byt ut headX och headY mot en lista

Ta bort fältet `headX` och `headY` och lägg till istället:

```java
private List<Point> snake = new ArrayList<>();
```

Importera `java.util.List` och `java.util.ArrayList`.

> **Obs!** Skriv importen för `java.util.List` själv. Det finns även en `java.awt.List`
> och eftersom vi importerar `java.awt.*` kan IntelliJ välja fel.

### Fyll listan i konstruktorn

Före timern skriv:

```java
snake.add(new Point(10, 10)); // huvud
snake.add(new Point(9, 10)); // kropp
snake.add(new Point(8, 10)); // svans
```

**Index 0 är alltid huvudet.** Ormen åker åt höger, så kroppen ligger till vänster om huvudet.

### Flytta ormen

Byt ut innehållet i `actionPerformed`:

```java
@Override
public void actionPerformed(ActionEvent e) {
    Point head = snake.get(0);
    Point newHead = new Point(head.x + dirX, head.y + dirY);
    
    snake.add(0, newHead);
    snake.remove(snake.size() - 1);
    
    repaint();
}
```

- `snake.get(0)` - Hämtar nuvarande huvud.
- `new Point(head.x + dirX, head.y + dirY)` - Nya huvudet, ett steg i riktningen.
- `snake.add(0, newHead)` - Lägger in nya huvudet på **index 0**, längst fram.
- `snake.remove(snake.size() - 1)` - Tar bort **sista** delen.

### Rita hela ormen

I `paintComponent`, byt ut den gamla `fillRect`-raden mot en loop:

```java
g.setColor(Color.GREEN);
for (Point p : snake) {
    g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
}

g.setColor(Color.YELLOW);
Point head = snake.get(0);
g.fillRect(head.x * CELL_SIZE, head.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
```

- Loopen ritar **varje** del av ormen i grönt.
- Sedan ritas huvudet igen i gult. Eftersom det ritas **sist** hamnar det ovanpå.

> **Kom ihåg:** Själva tanken är alltid i rutor, pixlar används bara när vi ritar.
> Varje `fillRect` behöver `* CELL_SIZE`!

### Resultat

En orm med gult huvud och grön kropp som följer exakt den väg som huvudet tar.

![Steg 5](bilder/steg5.gif)

## Steg 6: Mat

Maten är precis som huvudet: en position i rutnätet som ritas i en egen färg.

### Fält för maten

```java
private Point food;
private Random random = new Random();
```

Importera `java.util.Random`.

### Placera maten slumpmässigt

```java
private void placeFood() {
    int x = random.nextInt(GRID_WIDTH);
    int y = random.nextInt(GRID_HEIGHT);
    food = new Point(x, y);
}
```

`random.nextInt(n)` Ger ett slumptal från **0 till n - 1**.
`nextInt(GRID_WIDTH)` Ger alltså 0-19, precis hela spelplanen - slipper off-by-one!

> Vi använder konstanterna istället för att skriva `20`.
> Då fungerar koden även om man ändrar storleken på planen.

Anropa `placeFood()` i konstruktorn, efter att ormen skapats så det finns mat från början.

### Rita maten

I `paintComponent`, **före** ormen:

```java
g.setColor(Color.RED);
g.fillRect(food.x * CELL_SIZE, food.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
```

Maten ritas före ormen, så att ormen hamnar ovanpå när man åker över maten.

## Steg 7: Äta och växa

Nu ska ormen bli längre när man äter. Helt enkelt:
**när ormen äter tar vi inte bort svansen.** Då blir den en ruta längre.

I `actionPerformed`, byt ut `snake.remove(...)` med:

```java
snake.add(0, newHead);

if (newHead.equals(food)) {
    placeFood();
} else {
    snake.remove(snake.size() - 1);
}
```

- **Om** nya huvudet hamnar på maten: placera ny mat, och **behåll** svansen.
- **Annars**: ta bort svansen som vanligt.

> **Se upp: `==` eller `.equals`?**
> `newHead == food` fungerar **inte**! `==` kollar om det är *samma objekt i minnet*,
> och `newHead` är ett helt nytt objekt vi just skapat med `new Point(...)`. 
> Det blir alltid `false`, och ormen åker bara rakt över maten.
> `.equals` jämför istället **innehållet** (x och y). **Objekt använder `.equals`, tal använder `==`.**

### Resultat

Ormen äter maten, ny mat dyker upp på en random plats, och ormen blir en ruta längre

![Steg 7](bilder/steg6-7.gif)

## Steg 8: Game Over

Just nu kan ormen åka genom väggarna och genom sig själv. Nu ska spelet sluta när det händer!

### Fält för game over

```java
private boolean gameOver = false;
```

### Kolla krockar i actionPerformed

Efter att vi räknat ut `newHead`, men **innan** vi flyttar ormen:

```java
if (newHead.x < 0 || newHead.x >= GRID_WIDTH || newHead.y < 0 || newHead.y >= GRID_HEIGHT) {
    gameOver = true;
}
if (snake.contains(newHead)) {
    gameOver = true;
}
if (gameOver) {
    timer.stop();
    repaint();
    return;
}
```

Första if-satsen kollar om huvudet hamnar **utanför spelplanen**. Rutorna går från 0 till 19, så `>=GRID_WIDTH` betyder
utanför till höger. Andra if-satsen kollar om huvudet krockar med **kroppen**. `contains` letar igenom hela listan åt oss.

`return` gör att resten av metoden inte körs, så ormen flyttas aldrig.

### Rita "Game Over"

Längst ner i `paintComponent`:

```java
if (gameOver) {
    g.setColor(Color.WHITE);
    g.setFont(new Font("Arial", Font.BOLD, 40));
    g.drawString("Game Over", 140, 250);
}
```

Importera `java.awt.Font` (ingår redan om du har `java.awt.*`).

![Steg 8](bilder/steg8.gif)

## Steg 9: Poäng

### Fält för poäng

```java
private int score = 0;
```

### Öka poängen när ormen äter

```java
if (newHead.equals(food)) {
    placeFood();
    score++;
}
```

### Rita poängen

I `paintComponent`:

```java
g.setColor(Color.WHITE);
g.drawString("Score: " + score, 10, 20);
```

`10, 20` är pixlar från övre vänstra hörnet. Y måste vara större än 0, annars hamnar texten utanför fönstret!

### Bugg: maten kan hamna i ormen

Vi byter `placeFood()` till en `do-while`:

```java
private void placeFood() {
    do {
        int x = random.nextInt(GRID_WIDTH);
        int y = random.nextInt(GRID_HEIGHT);
        food = new Point(x, y);
    } while (snake.contains(food));
}
```

`do-while` körs **alltid minst en gång**, sedan igen så länge maten ligger på ormen.

> Vi måste skapa maten först innan vi kan kolla om den ligger fel, därför `do-while` och inte vanligt `while`.

## Steg 10: Ingen U-sväng

Åker ormen uppåt och man trycker nedåt svänger den rakt in i sig själv och dör.

### Lägg till villkor i keyPressed

```java
if (e.getKeyCode() == KeyEvent.VK_RIGHT && dirX != -1) { dirX = 1; dirY = 0; }
else if (e.getKeyCode() == KeyEvent.VK_LEFT && dirX != 1) { dirX = -1; dirY = 0; }
else if (e.getKeyCode() == KeyEvent.VK_UP && dirY != 1) { dirX = 0; dirY = -1; }
else if (e.getKeyCode() == KeyEvent.VK_DOWN && dirY != -1) { dirX = 0; dirY = 1; }
```

`&&` betyder att **båda** måste vara sanna. Höger fungerar bara om vi **inte** redan åker vänster (`dirX != -1`).

> ⚠️Upp/ner ska kolla `dirY`, inte `dirX`! Y-led avgör om man åker upp eller ner

## Färdigt spel 🎉

![Färdigt spel](bilder/snake.gif)