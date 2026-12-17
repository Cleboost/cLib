# cLib (`com.cleboost.clib`)

Petite bibliothèque Java sans Gradle ni dépendance externe, prête à être copiée dans vos TP.

## Structure

```text
cLib/
├── src/
│   ├── com/cleboost/clib/
│   │   ├── Ansi.java              <- Constantes et helpers couleurs/styles ANSI
│   │   ├── MenuBuilder.java       <- Création et gestion de menus console
│   │   ├── RandomUtils.java       <- Aléatoire (int, double, chance, pick, shuffle)
│   │   └── TableBuilder.java      <- Affichage de tableaux ASCII formatés
│   └── fr/btsciel/
│       └── In.java                <- Classe de saisie clavier (package fr.btsciel)
├── examples/
│   ├── AnsiExample.java           <- Exemples Ansi prêts à lancer
│   ├── MenuBuilderExample.java    <- Exemples MenuBuilder prêts à lancer
│   ├── RandomUtilsExample.java    <- Exemples RandomUtils prêts à lancer
│   └── TableBuilderExample.java   <- Exemples TableBuilder prêts à lancer
└── test/
    └── com/cleboost/clib/
        ├── AnsiTest.java          <- Tests autonomes Ansi
        ├── MenuBuilderTest.java   <- Tests autonomes MenuBuilder
        ├── RandomUtilsTest.java   <- Tests autonomes RandomUtils
        └── TableBuilderTest.java  <- Tests autonomes TableBuilder
```

## Utilisation de `MenuBuilder`

### Mode simple (récupérer le choix pour un `switch`)

```java
import com.cleboost.clib.MenuBuilder;

int choix = new MenuBuilder()
        .addOption("Option 1")
        .addOption("Option 2")
        .ask();

switch (choix) {
    case 1 -> System.out.println("Choix 1");
    case 2 -> System.out.println("Choix 2");
}
```

Affichage produit :

```text
[1] Option 1
[2] Option 2

Votre choix : 
```

### Mode avec actions et boucle automatique

```java
import com.cleboost.clib.MenuBuilder;

new MenuBuilder("Menu Principal")
        .addOption("Option 1", () -> System.out.println("Action 1"))
        .addOption("Option 2", () -> System.out.println("Action 2"))
        .addExitOption("Quitter", () -> System.out.println("Au revoir !"))
        .loop();
```

## Utilisation de `TableBuilder`

```java
import com.cleboost.clib.TableBuilder;
import com.cleboost.clib.TableBuilder.Align;

TableBuilder.of("ID", "Nom", "Note")
        .align(0, Align.RIGHT)
        .align(2, Align.RIGHT)
        .addRow(1, "Alice", 18.5)
        .addRow(2, "Bob", 12)
        .print();

// Depuis une liste d'entités (ex: ArrayList<Person>) :
TableBuilder.of("Nom", "Age")
        .addRows(people, Person::getName, Person::getAge)
        .addRowFrom(bob, Person::getName, Person::getAge)
        .print();
```

## Utilisation de `Ansi`

```java
import com.cleboost.clib.Ansi;

System.out.println(Ansi.GREEN + "Succès !" + Ansi.RESET);
System.out.println(Ansi.colorize("Erreur critique", Ansi.BOLD, Ansi.RED));
System.out.println(Ansi.gradient("Dégradé !", 0, 220, 255, 255, 50, 200, Ansi.BOLD));
```

## Utilisation de `RandomUtils`

```java
import com.cleboost.clib.RandomUtils;

int de = RandomUtils.randomInt(1, 6);
double note = RandomUtils.randomDouble(0.0, 20.0);
boolean critique = RandomUtils.chance(0.25);
String gagnant = RandomUtils.pick(List.of("Alice", "Bob"));
```

## Compiler et lancer les tests

```bash
javac -d out src/fr/btsciel/In.java src/com/cleboost/clib/*.java test/com/cleboost/clib/*.java
java -cp out com.cleboost.clib.AnsiTest
java -cp out com.cleboost.clib.MenuBuilderTest
java -cp out com.cleboost.clib.RandomUtilsTest
java -cp out com.cleboost.clib.TableBuilderTest
```
