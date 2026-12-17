# cLib (`com.cleboost.clib`)

Petite bibliothèque Java sans Gradle ni dépendance externe, prête à être copiée dans vos TP.

## Structure

```text
cLib/
├── src/
│   ├── com/cleboost/clib/
│   │   └── MenuBuilder.java     <- Création et gestion de menus console
│   └── fr/btsciel/
│       └── In.java              <- Classe de saisie clavier (package fr.btsciel)
├── examples/
│   └── MenuBuilderExample.java  <- Exemples d'utilisation prêts à lancer
└── test/
    └── com/cleboost/clib/
        └── MenuBuilderTest.java <- Tests autonomes (sans JUnit)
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

## Compiler et lancer les tests

```bash
javac -d out src/fr/btsciel/In.java src/com/cleboost/clib/MenuBuilder.java test/com/cleboost/clib/MenuBuilderTest.java
java -cp out com.cleboost.clib.MenuBuilderTest
```
