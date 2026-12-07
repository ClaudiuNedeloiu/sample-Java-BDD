# language: ro
@ui @google @romana
Functionalitate: Calculatorul Google
  Acelasi calculator, testat cu cuvinte cheie Gherkin in limba romana.

  Context:
    Dat fiind utilizatorul are calculatorul Google deschis

  Scenariu: Adunare simpla
    Cand utilizatorul calculeaza "2+2"
    Atunci rezultatul afisat este "4"

  Structura scenariu: Operatii cu "<expresie>"
    Cand utilizatorul calculeaza "<expresie>"
    Atunci rezultatul afisat este "<rezultat>"

    Exemple:
      | expresie | rezultat |
      | 10-3     | 7        |
      | 6*7      | 42       |
      | 81/9     | 9        |
