# cLib (`com.cleboost.clib`)

Petite bibliothèque Java sans Gradle ni dépendance externe, prête à être copiée dans vos TP.

## Structure

```text
cLib/
├── src/
│   ├── com/cleboost/clib/
│   │   ├── MenuBuilder.java       <- Création et gestion de menus console
│   │   └── TableBuilder.java      <- Affichage de tableaux ASCII formatés
│   └── fr/btsciel/
│       └── In.java                <- Classe de saisie clavier (package fr.btsciel)
├── examples/
│   ├── MenuBuilderExample.java    <- Exemples MenuBuilder prêts à lancer
│   └── TableBuilderExample.java   <- Exemples TableBuilder prêts à lancer
└── test/
    └── com/cleboost/clib/
        ├── MenuBuilderTest.java   <- Tests autonomes MenuBuilder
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

## Compiler et lancer les tests

```bash
javac -d out src/fr/btsciel/In.java src/com/cleboost/clib/*.java test/com/cleboost/clib/*.java
java -cp out com.cleboost.clib.MenuBuilderTest
java -cp out com.cleboost.clib.TableBuilderTest
```
