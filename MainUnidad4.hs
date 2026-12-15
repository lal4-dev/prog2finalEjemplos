miMap :: (a -> b) -> [a] -> [b]
miMap _ []     = []
miMap f (x:xs) = f x : miMap f xs

dobles :: [Int] -> [Int]
dobles = miMap (*2)

esParLen :: [a] -> Bool
esParLen = even . length

-- Solo para ejecutar en PC (runghc Unidad4.hs). NO escribir 'main' en pizarrón:
main :: IO ()
main = do
    print (miMap (*2) [1,2,3])
    print (take 5 (dobles [1..]))
    print (esParLen "Hola")

{-
===============================================================================
UNIDAD 4 — EXPLICACIÓN PASO A PASO Y TEORÍA CONECTADA
===============================================================================

1) PILARES DE HASKELL Y PARADIGMA FUNCIONAL
   - Declarativo (dice QUÉ resultado buscar, no el cómo paso a paso).
   - Funcional PURO (sin variables mutables, sin bucles -> usa recursividad,
     sin efectos laterales -> cumple TRANSPARENCIA REFERENCIAL).
   - No estricto / Perezoso (Lazy Evaluation).
   - Fuertemente y estáticamente tipado (con inferencia de tipos).

2) miMap :: (a -> b) -> [a] -> [b]
   miMap _ []     = []
   miMap f (x:xs) = f x : miMap f xs
   - FUNCIÓN DE ORDEN SUPERIOR: recibe una función (a -> b) como parámetro y
     (por currificación) puede devolver una nueva función o un valor.
   - POLIMORFISMO PARAMÉTRICO: 'a' y 'b' son variables de tipo (minúscula);
     opera sobre listas de cualquier tipo (las listas son homogéneas).
   - CURRIFICACIÓN (Currying): en Haskell toda función recibe UN solo argumento.
     Como '->' asocia a la derecha, la firma real es (a -> b) -> ([a] -> [b]).
   - PATTERN MATCHING + RECURSIVIDAD (se evalúa de arriba hacia abajo):
     * Caso base: '[]' (lista vacía). '_' es el PATRÓN SUBRAYADO (comodín):
       unifica con cualquier función sin guardarla porque no se usa.
     * Caso recursivo: '(x:xs)' desarma la lista en cabeza 'x' y cola 'xs';
       aplica 'f x' y con el constructor infijo '(:)' lo pega adelante de la
       llamada recursiva.

3) dobles :: [Int] -> [Int]
   dobles = miMap (*2)
   - APLICACIÓN PARCIAL: pasamos solo 1 argumento a miMap y obtenemos una
     NUEVA FUNCIÓN de tipo [Int] -> [Int] a la espera de una lista.
   - SECCIÓN DE OPERADOR: (*2) fija un operando del operador infijo (*),
     equivale a la expresión lambda (\x -> x * 2).

4) esParLen :: [a] -> Bool
   esParLen = even . length
   - COMPOSICIÓN DE FUNCIONES (.): operador de orden superior con firma
     (.) :: (b -> c) -> (a -> b) -> a -> c (infixr 9).
   - Se lee y ejecuta de derecha a izquierda: (even . length) xs = even (length xs).
   - Restricción: el tipo de salida de length (Int) debe coincidir exactamente
     con el tipo de entrada de even (Int -> Bool).

5) PRUEBAS DE EVALUACIÓN EN PIZARRÓN (GHCi)
   - Traza obligatoria de: miMap (*2) [1,2,3]
     (Aclarar que [1,2,3] es internamente 1 : (2 : (3 : [])))
       miMap (*2) (1 : [2,3])
       = (*2) 1 : miMap (*2) [2,3]
       = 2 : ((*2) 2 : miMap (*2) [3])
       = 2 : (4 : ((*2) 3 : miMap (*2) []))
       = 2 : (4 : (6 : []))
       = [2,4,6]
   - EVALUACIÓN PEREZOSA (Lazy Evaluation): take 5 (dobles [1..])
     * [1..] es una lista infinita. En evaluación ansiosa (Java/C) colapsaría
       la memoria antes de llamar a take.
     * En Haskell (perezosa), solo evalúa bajo demanda los 5 elementos que pide
       take y devuelve [2,4,6,8,10].

===============================================================================
PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 4)
===============================================================================
- ¿Por qué miMap cumple con "recibe una función y devuelve una función o un valor"?
  Por currificación: miMap :: (a -> b) -> ([a] -> [b]). Con 1 argumento
  (dobles = miMap (*2)) devuelve una FUNCIÓN; con los 2 argumentos
  (miMap (*2) [1,2,3]) devuelve un VALOR ([2,4,6]).

- ¿Por qué funciona esParLen "Hola" si espera [a] y "Hola" es String?
  Porque en Haskell String es un sinónimo de [Char] ("Hola" == ['H','o','l','a']),
  así que la variable de tipo 'a' se instancia como Char.

- ¿Por qué (*2) es igual a (2*), pero (^2) NO es igual a (2^)?
  Porque (*) es conmutativo y (^) no: (^2) es (\x -> x ^ 2), mientras que
  (2^) es (\x -> 2 ^ x).

- ¿Qué significa que miMap cumpla transparencia referencial?
  Que es una función pura sin efectos secundarios: miMap (*2) [1,2,3] siempre
  devuelve [2,4,6] y podés reemplazar esa expresión por su resultado en
  cualquier lugar del programa sin alterar nada.

- ¿Qué otro polimorfismo existe además del paramétrico?
  Polimorfismo por clases de tipos (ad-hoc / sobrecarga), que restringe con
  '=>' a clases como Eq, Ord o Num (ej. dobles :: Num a => [a] -> [a]).

- ¿Y si te piden GUARDAS en el pizarrón? (4 líneas de respaldo)
  miFilter :: (a -> Bool) -> [a] -> [a]
  miFilter _ [] = []
  miFilter p (x:xs)
      | p x       = x : miFilter p xs
      | otherwise = miFilter p xs

===============================================================================
PREGUNTAS REALES DE FINAL (UNIDAD 4)
===============================================================================
1) "¿Qué son las funciones de orden superior? Explique una."
   - Son funciones que cumplen al menos una de dos condiciones: reciben una o
     más funciones como argumento, o devuelven una función como resultado (en
     Haskell las funciones son ciudadanos de primera clase).
   - Ej.: map :: (a -> b) -> [a] -> [b]. Recibe una función de transformación y
     una lista, y devuelve una lista nueva aplicando esa función a cada elemento
     (ej. map (*2) [1,2,3] ==> [2,4,6]).

2) "¿Qué es el Pattern Matching (Encaje de Patrones)?"
   - Es un mecanismo que permite evaluar la forma o estructura de un argumento
     para elegir qué ecuación de una función ejecutar, permitiendo al mismo
     tiempo desarmar datos compuestos en sus partes (como cabeza y cola con
     (x:xs) o los componentes de una tupla con (x, y)). Se evalúa de arriba
     hacia abajo y de izquierda a derecha.

3) "¿Qué es la Currificación (Currying)?"
   - Es el principio según el cual en Haskell todas las funciones reciben
     exactamente un único argumento. Cuando una función parece recibir varios
     parámetros (suma :: Int -> Int -> Int), en realidad tiene tipo
     Int -> (Int -> Int): recibe el primero y devuelve una nueva función que
     queda esperando el segundo. Esto hace posible la aplicación parcial de
     forma natural (ej. esPar = multiploDe 2).

4) "¿Qué es la Evaluación Perezosa (Lazy Evaluation) frente a la Ansiosa?"
   - La evaluación ansiosa (Java, C) evalúa todos los argumentos antes de
     invocar a la función. La evaluación perezosa (Haskell) aplica primero la
     definición de la función y no evalúa ninguna expresión hasta que sea
     estrictamente necesario para producir el resultado.
   - Ej. con estructuras infinitas: naturales = [1..] y take 5 naturales
     devuelve [1,2,3,4,5] porque solo evalúa los 5 elementos pedidos; en un
     lenguaje ansioso intentar construir la lista infinita colapsaría.

5) "Escriba una función recursiva usando sintaxis de listas y explique
   Pattern Matching y Currificación sobre ella."
     length' :: [a] -> Int
     length' []     = 0
     length' (_:xs) = 1 + length' xs
   - Pattern Matching: inspecciona la estructura de la lista en orden. Si
     coincide con [] (lista vacía) ejecuta el caso base y devuelve 0. Si
     coincide con (_:xs) (al menos 1 elemento), descarta la cabeza con el patrón
     subrayado '_' y extrae la cola 'xs' para la llamada recursiva.
   - Currificación: el operador (+) es en realidad una función currificada de
     tipo Int -> (Int -> Int). En 1 + length' xs, primero se aplica (+) al 1,
     lo que devuelve una nueva función a la espera del segundo entero (el que
     retorne length' xs) para completar la suma.
-}