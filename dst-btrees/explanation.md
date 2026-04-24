# 2-3 Tree Implementation: Bug Report & Explanations

Durante la implementación del Árbol 2-3, el algoritmo resultó ser un desafío técnico interesante debido a los casos borde que surgen al propagar estados (splits y underflows) a través del árbol. A continuación, presento los tres problemas (bugs) más difíciles que encontré y cómo los solucioné:

### 1. Índices Incorrectos Tras la Fusión (Fusion)
**El Bug:** Durante la operación de `remove`, cuando dos nodos hojas (ambos 2-nodes) se fusionaban tras un underflow, las pruebas fallaban intermitentemente con `NullPointerException` en operaciones posteriores.
**La Causa:** En el método `fuse`, después de combinar `left` y `right` bajando el separador del padre, olvidaba compactar correctamente los arreglos `entries` y `children` del nodo padre. El padre mantenía punteros "fantasmas" hacia nodos vacíos o posiciones nulas, lo que corrompía la estructura al intentar navegar por el árbol más tarde.
**La Solución:** Ajusté el método para sobreescribir explícitamente las entradas del padre y limpiar los índices finales. Si la fusión ocurría en `leftIdx == 0`, desplazaba `entries[1]` a `entries[0]` y `children[2]` a `children[1]`. Finalmente, me aseguré de asignar `null` a `entries[1]` y `children[2]` del padre y reducir su `numKeys`.

### 2. Redistribución: Punteros Perdidos en Nodos Internos
**El Bug:** La redistribución funcionaba bien en las hojas, pero cuando el underflow ocurría en un nodo interno, ciertos hijos (subárboles enteros) "desaparecían" del árbol después de la rotación.
**La Causa:** Al tomar prestada una clave de un hermano de tipo 3-node, estaba moviendo correctamente la clave separadora del padre hacia el nodo vacío, y reemplazando la del padre con la del hermano. Sin embargo, omití mover el puntero del hijo correspondiente (`children[0]` o `children[2]`) que debe viajar junto con la clave hacia el nodo que sufre el underflow.
**La Solución:** Añadí las actualizaciones de punteros de hijos en `redistributeFromLeft` y `redistributeFromRight`. Por ejemplo, al redistribuir desde la izquierda, el nodo vacío recibe el hijo más a la derecha del hermano (`empty.children[0] = left.children[2]`), manteniendo el orden invariante del árbol de búsqueda.

### 3. Pérdida del Nodo Raíz en Splits en Cascada
**El Bug:** Al insertar grandes cantidades de claves secuenciales, el árbol no crecía en altura correctamente; la búsqueda de claves insertadas anteriormente de repente devolvía `null`.
**La Causa:** En la función principal de inserción recursiva, cuando un split llegaba hasta la raíz, el método `insert` devolvía el `SplitResult` promovido. Sin embargo, olvidaba reasignar correctamente la nueva raíz. Solo manejaba splits internos pero ignoraba el retorno en la llamada a nivel superior `put(K, V)`.
**La Solución:** En el método público `put`, verifiqué explícitamente el resultado de la llamada a `insert`. Si devolvía un `SplitResult` no nulo, instanciaba un nuevo `Node` (la nueva raíz) con la clave promovida, y establecía la antigua raíz como `children[0]` y el `newRight` devuelto como `children[1]`. Esto permitió que el árbol creciera hacia arriba correctamente.
