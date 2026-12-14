{- =========================================================================
   UNIDAD 4 (VERSIÓN PIZARRÓN):
   Funciones de Orden Superior, Polimorfismo Paramétrico, Recursividad,
   Pattern Matching, Patrón Subrayado (_), Currificación, Aplicación Parcial,
   Secciones, Composición y Lazy Evaluation.
   ========================================================================= -}

-- 1. ORDEN SUPERIOR + POLIMORFISMO PARAMÉTRICO + CURRIFICACIÓN + PATTERN MATCHING
--    '->' asocia a la derecha: equivale a (a -> b) -> ([a] -> [b])

miMap :: (a -> b) -> [a] -> [b]
miMap _ []     = []                 -- Caso base: '_' ignora 'f' (patrón subrayado)
miMap f (x:xs) = f x : miMap f xs   -- Caso recursivo: ':' construye la nueva lista


-- 2. APLICACIÓN PARCIAL + SECCIÓN DE OPERADOR
--    (*2) equivale a (\x -> x * 2). Al pasar solo 1 argumento a miMap,
--    devuelve una NUEVA FUNCIÓN de tipo [Int] -> [Int].

dobles :: [Int] -> [Int]
dobles = miMap (*2)


-- 3. COMPOSICIÓN DE FUNCIONES (.)
--    (.) :: (b -> c) -> (a -> b) -> a -> c
--    Se lee y ejecuta de derecha a izquierda: (even . length) xs = even (length xs).

tieneLongitudPar :: [a] -> Bool
tieneLongitudPar = even . length


-- 4. EVALUACIÓN PEREZOSA (Lazy Evaluation) con estructura infinita
--    En un lenguaje ansioso (Java/C) intentar construir [1..] colapsaría la memoria.

naturales :: [Int]
naturales = [1..]


-- SOLO PARA PROBAR EN NAVEGADOR / runghc MainUnidad4.hs
-- (En el pizarrón NO escribas main = do; solo anotá las pruebas de GHCi abajo)

main :: IO ()
main = do
    print (miMap (*2) [1, 2, 3])     -- [2,4,6]
    print (dobles [10, 20, 30])      -- [20,40,60]
    print (tieneLongitudPar "Hola")  -- True (String es [Char], longitud 4)
    print (take 5 naturales)         -- [1,2,3,4,5] (Lazy: solo calcula 5)
    print (take 5 (dobles naturales))-- [2,4,6,8,10] (Lazy: miMap sobre lista infinita!)


{- =========================================================================
   GUÍA RÁPIDA Y PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 4)
   =========================================================================

   ORDEN PARA ESCRIBIR EN EL PIZARRÓN (solo las 4 funciones, ~10 líneas):
     1) miMap     -> Orden superior, polimorfismo paramétrico, recursividad,
                     pattern matching ([], (x:xs), _), currificación.
     2) dobles    -> Aplicación parcial + sección (*2).
     3) tieneLongitudPar -> Composición (.) + String = [Char].
     4) naturales -> Lazy evaluation con take 5 naturales y take 5 (dobles naturales).

   PREGUNTAS TRAMPA QUE TE PUEDEN HACER SOBRE ESTE CÓDIGO:

   1) Haceme la traza paso a paso de: miMap (*2) [1, 2, 3]
      Recordá que [1, 2, 3] equivale a 1 : (2 : (3 : [])).
      miMap (*2) (1 : [2, 3])
      -> (*2) 1 : miMap (*2) [2, 3]
      -> 2 : ((*2) 2 : miMap (*2) [3])
      -> 2 : (4 : ((*2) 3 : miMap (*2) []))
      -> 2 : (4 : (6 : []))
      -> [2, 4, 6]

   2) ¿Por qué miMap también "devuelve una función"?
      Por currificación: en Haskell toda función toma un único argumento.
      Como '->' asocia a la derecha, miMap :: (a -> b) -> ([a] -> [b]).
      Si le paso solo (*2) (aplicación parcial, en dobles = miMap (*2)),
      devuelve una función [Int] -> [Int] que queda esperando la lista.

   3) ¿Por qué pusiste '_' en miMap _ [] = []?
      Es el patrón subrayado (comodín): unifica con cualquier función que
      le pasen, sin ligarla a una variable porque en el caso base no se usa.

   4) ¿Por qué funciona tieneLongitudPar "Hola" si recibe [a] y "Hola" es String?
      Porque en Haskell String es un sinónimo de [Char], así que la variable
      de tipo 'a' se instancia como Char.

   5) ¿Por qué (*2) da lo mismo que (2*), pero (^2) NO da lo mismo que (2^)?
      Porque (*) es conmutativo, pero (^) no:
      (^2) equivale a (\x -> x ^ 2)  |  (2^) equivale a (\x -> 2 ^ x).

   6) ¿Qué significa que miMap cumpla transparencia referencial?
      Que es una función pura sin efectos secundarios: miMap (*2) [1,2,3]
      siempre da [2,4,6] y podés reemplazar la expresión por su valor en
      cualquier parte del programa sin alterar nada.

   7) ¿Qué otro polimorfismo existe en Haskell además del paramétrico?
      El polimorfismo por clases de tipos (ad-hoc / sobrecarga): restringe
      la variable de tipo a una clase como Eq, Ord o Num.
      Ej.: cambiar dobles :: [Int] -> [Int] por dobles :: Num a => [a] -> [a]
      permite usarla con Int, Integer, Float y Double.

   8) Si te piden GUARDAS en el pizarrón, escribí miFilter (4 líneas):
      miFilter :: (a -> Bool) -> [a] -> [a]
      miFilter _ [] = []
      miFilter p (x:xs)
        | p x       = x : miFilter p xs
        | otherwise = miFilter p xs
   ========================================================================= -}
