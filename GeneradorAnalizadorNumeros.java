import java.io.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import javazoom.jl.player.Player;

public class GeneradorAnalizadorNumeros {
    // Método principal - punto de entrada del programa
    public static void main(String[] args) {
        mostrarMenuPrincipal(); // Inicia el programa mostrando el menú
    }

    // ------------------ IMPRESION DEL MENU PRINCIPAL ------------------
    // Muestra el menú principal y maneja la selección del usuario
    public static void mostrarMenuPrincipal() {
        Scanner sc = new Scanner(System.in); // Crea objeto para leer entrada del usuario

        // Imprime el menú en consola
        System.out.println("=========================================================");
        System.out.println("=== GENERADOR Y ANALIZADOR DE NÚMEROS ALEATORIOS UMG ===");
        System.out.println("1. Generar números aleatorios");
        System.out.println("2. Leer archivo y ordenar");
        
        int opcionPrincipal = sc.nextInt(); // Lee la opción elegida por el usuario

        // Ejecuta la acción según la opción elegida
        if (opcionPrincipal == 1) {
            generarNumeros(); // Opción 1: Genera archivo con números aleatorios
        } else if (opcionPrincipal == 2) {
            menuOrdenamiento(); // Opción 2: Lee archivo y ordena los números
        } else {
            System.out.println("Opción inválida"); // Opción inválida
        }
    }

    // ------------------ GENERADOR DE NUMEROS ALEATORIOS ------------------
    // Genera números aleatorios según la cantidad especificada por el usuario
    public static void generarNumeros() {
        Scanner scanner = new Scanner(System.in);
        int totalNumeros = 0;
        
        // Solicitar y validar la cantidad de números
        while (true) {
            try {
                System.out.print("Ingrese la cantidad de números a generar: ");
                totalNumeros = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer después de nextInt()
                
                // Validar que sea un número positivo
                if (totalNumeros <= 0) {
                    System.out.println("Error: Debe ingresar un número mayor a 0");
                    continue;
                }
                
                // Confirmación para cantidades muy grandes
                if (totalNumeros > 1_000_000) {
                    System.out.print("Advertencia: Generará " + String.format("%,d", totalNumeros) + 
                                " números. ¿Continuar? (s/n): ");
                    String respuesta = scanner.nextLine().trim().toLowerCase();
                    if (!respuesta.equals("s")) {
                        System.out.println("Operación cancelada\n");
                        mostrarMenuPrincipal();
                        return;
                    }
                }
                
                break; // Salir del bucle si la entrada es válida
                
            } catch (InputMismatchException e) {
                System.out.println("Error: Debe ingresar un número entero válido");
                scanner.nextLine(); // Limpiar buffer
            }
        }
        
        int rangoMin = -100_000_000;     // Valor mínimo (-100 millones)
        int rangoMax = 100_000_000;      // Valor máximo (+100 millones)
        String nombreArchivo = "numeros.txt"; // Nombre del archivo de salida
        
        System.out.println("\nGenerando " + String.format("%,d", totalNumeros) + " números...");
        
        // Try-with-resources: cierra automáticamente el BufferedWriter
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombreArchivo))) {
            // Bucle que genera cada número
            for (int i = 0; i < totalNumeros; i++) {
                // Genera un número aleatorio en el rango especificado
                int numero = ThreadLocalRandom.current().nextInt(rangoMin, rangoMax + 1);
                
                // Escribe el número como texto en el archivo
                bw.write(Integer.toString(numero));
                
                // Agrega coma después de cada número, excepto el último
                if (i < totalNumeros - 1) bw.write(",");
                
                // Mostrar progreso cada 10% (opcional, útil para cantidades grandes)
                if (totalNumeros > 10_000 && (i + 1) % (totalNumeros / 10) == 0) {
                    int porcentaje = (int) (((i + 1) / (double) totalNumeros) * 100);
                    System.out.println("Progreso: " + porcentaje + "%");
                }
            }
            
            // IMPORTANTE: Forzar escritura al disco
            bw.flush();
            
            // Confirma que el archivo fue creado
            System.out.println("\n✓ Archivo generado exitosamente: " + nombreArchivo);
            System.out.println("Total de números: " + String.format("%,d", totalNumeros) + "\n");
            
        } catch (IOException e) {
            // Captura errores de escritura (sin espacio, sin permisos, etc.)
            System.err.println("Error al generar el archivo: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Regresa al menú principal (fuera del try-catch)
        mostrarMenuPrincipal();
    }

    
    // ------------------ REPRODUCIR CANCION ------------------
    // Clase interna para manejar la reproducción de música MP3
    public static class MP3Player {
        private String mp3File; // Ruta del archivo MP3 a reproducir
        private Player player;  // Objeto de JLayer que reproduce el audio
        private Thread playThread;  // Hilo separado para ejecutar la música en paralelo
        private volatile boolean running = false;   // Bandera para controlar la reproducción
                                                    // 'volatile' permite que múltiples hilos
                                                    // vean los cambios inmediatamente

        // Constructor: recibe la ruta del archivo MP3 y la guarda
        public MP3Player(String mp3File) {
            this.mp3File = mp3File; // 'this' diferencia entre el parámetro y el atributo
        }

        // Método para iniciar la reproducción de música
        public void play() {
            running = true; // Activa la bandera de reproducción
            
            // Crea un nuevo hilo usando una lambda (función anónima)
            playThread = new Thread(() -> {
                try {
                    // Abre el archivo MP3 para lectura
                    FileInputStream fis = new FileInputStream(mp3File);
                    // Envuelve el stream en un buffer para lectura más eficiente
                    BufferedInputStream bis = new BufferedInputStream(fis);
                    // Crea el reproductor con el stream de audio
                    player = new Player(bis);
                    
                    // Bucle que mantiene la música reproduciéndose
                    while (running) {   // Mientras la bandera esté activa
                        player.play(); // Reproduce la canción (bloquea hasta que termine)
                        
                        // Si la canción terminó y aún debe seguir reproduciendo
                        if (running && player.isComplete()) {
                            player.close(); // Cierra el reproductor anterior
                            // Crea nuevas instancias para reiniciar desde el principio
                            fis = new FileInputStream(mp3File); // Reabre el archivo
                            bis = new BufferedInputStream(fis); // Nuevo buffer
                            player = new Player(bis); // Nuevo reproductor
                        }
                    }
                } catch (Exception e) {
                    // Captura cualquier error (archivo no encontrado, formato inválido, etc.)
                    System.err.println("Error reproduciendo música: " + e.getMessage());
                }
            });
            playThread.start(); // Inicia el hilo (comienza la ejecución en paralelo)
        }

        // Método para detener la reproducción
        public void stop() {
            running = false; // Desactiva la bandera (el while terminará)
            
            // Cierra el reproductor si existe
            if (player != null) {
                player.close(); // Libera recursos del reproductor
            }
            
            // Espera a que el hilo de música termine
            if (playThread != null) {
                try {
                    playThread.join(1000); // Espera máximo 1 segundo (1000 ms)
                } catch (InterruptedException e) {
                    // Si el hilo es interrumpido, marca el hilo actual como interrumpido
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
    
    // ------------------ MENÚ DE ORDENAMIENTO ------------------
    // Muestra opciones de algoritmos de ordenamiento y ejecuta el elegido
    public static void menuOrdenamiento() {
        Scanner sc = new Scanner(System.in); // Para leer la entrada del usuario
        
        // Muestra las 8 opciones de algoritmos
        System.out.println("\nSeleccione método de ordenamiento:");
        System.out.println("1. Burbuja");
        System.out.println("2. Conteo");
        System.out.println("3. Montículos (Heap Sort)");
        System.out.println("4. Inserción");
        System.out.println("5. Mezcla (Merge Sort)");
        System.out.println("6. Rápido (Quick Sort)");
        System.out.println("7. Selección");
        System.out.println("8. Shell Sort");
        
        int opcion = sc.nextInt(); // Lee la opción del usuario
        
        // Lee el archivo de números y los carga en un array
        int[] numeros = leerArchivo("numeros.txt");
        
        // Crea el reproductor de música con el archivo MP3
        MP3Player musica = new MP3Player("song.mp3");
        
        // Inicia la reproducción de música (en hilo separado)
        musica.play();
        
        // Marca el tiempo inicial (en nanosegundos para máxima precisión)
        long inicio = System.nanoTime();
        
        // Switch que ejecuta el algoritmo elegido
        switch(opcion) {
            case 1: burbuja(numeros); break;          // Algoritmo Burbuja
            case 2: countingSort(numeros); break;     // Algoritmo de Conteo
            case 3: heapSort(numeros); break;         // Heap Sort
            case 4: insercion(numeros); break;        // Algoritmo de Inserción
            case 5: mergeSort(numeros, 0, numeros.length-1); break; // Merge Sort (recursivo)
            case 6: quickSort(numeros, 0, numeros.length-1); break; // Quick Sort (recursivo)
            case 7: seleccion(numeros); break;        // Algoritmo de Selección
            case 8: shellSort(numeros); break;        // Shell Sort
            default: 
                System.out.println("Opción inválida"); // Si la opción no es 1-8
                return; // Sale del método sin continuar
        }
        
        // Marca el tiempo final después del ordenamiento
        long fin = System.nanoTime();
        
        // Detiene la música
        musica.stop();
        
        // Calcula la duración: diferencia de tiempos dividida entre 1 millón
        // para convertir de nanosegundos a milisegundos
        long duracionMs = (fin - inicio) / 1_000_000;
        System.out.println("Tiempo de ejecución: " + duracionMs + " ms");
        
        // Switch moderno (Java 14+) que retorna un valor
        // Asigna el nombre del archivo según el algoritmo usado
        String nombreArchivo = switch(opcion) {
            case 1 -> "ordenado_burbuja.txt";
            case 2 -> "ordenado_conteo.txt";
            case 3 -> "ordenado_heap.txt";
            case 4 -> "ordenado_insercion.txt";
            case 5 -> "ordenado_merge.txt";
            case 6 -> "ordenado_quick.txt";
            case 7 -> "ordenado_seleccion.txt";
            case 8 -> "ordenado_shell.txt";
            default -> "ordenado.txt"; // Caso por defecto (no debería llegar aquí)
        };
        
        // Guarda el array ordenado en el archivo
        guardarArchivo(numeros, nombreArchivo);
        
        // Regresa al menú principal
        mostrarMenuPrincipal();
    }
    
    // ------------------ MÉTODOS DE LECTURA/ESCRITURA ------------------
    // Lee un archivo de texto con números separados por comas y retorna un array
    public static int[] leerArchivo(String nombreArchivo) {
        try {
            // Crea un lector de archivo con buffer para eficiencia
            BufferedReader br = new BufferedReader(new FileReader(nombreArchivo));
            
            // Lee toda la primera línea (asume que todos los números están en una línea)
            String linea = br.readLine();
            
            // Cierra el archivo para liberar recursos
            br.close();
            
            // VALIDACIÓN: Verifica si la línea es null o está vacía
            if (linea == null || linea.trim().isEmpty()) {
                System.err.println("Error: El archivo está vacío o no tiene contenido válido");
                mostrarMenuPrincipal();
                return new int[0]; // Retorna array vacío
            }
            
            // Divide la línea por comas, creando un array de Strings
            // Ejemplo: "5,3,8" → ["5", "3", "8"]
            String[] partes = linea.split(",");
            
            // VALIDACIÓN: Verifica que haya al menos un número
            if (partes.length == 0) {
                System.err.println("Error: No se encontraron números en el archivo");
                mostrarMenuPrincipal();
                return new int[0];
            }
            
            // Crea un array de enteros del mismo tamaño
            int[] numeros = new int[partes.length];
            
            // Convierte cada String a int y lo guarda en el array
            for (int i = 0; i < partes.length; i++) {
                try {
                    numeros[i] = Integer.parseInt(partes[i].trim()); // "5" → 5
                } catch (NumberFormatException e) {
                    System.err.println("Error: Formato de número inválido en posición " + i + ": " + partes[i]);
                    mostrarMenuPrincipal();
                    return new int[0];
                }
            }
            
            System.out.println("✓ Archivo leído correctamente: " + partes.length + " números cargados");
            return numeros; // Retorna el array de enteros
            
        } catch (FileNotFoundException e) {
            // Archivo no existe
            System.err.println("Error: No se encontró el archivo '" + nombreArchivo + "'");
            System.err.println("Por favor, primero genere el archivo usando la opción 1 del menú");
            mostrarMenuPrincipal();
            return new int[0];
            
        } catch (IOException e) {
            // Otros errores de lectura (sin permisos, etc.)
            System.err.println("Error al leer el archivo: " + e.getMessage());
            e.printStackTrace();
            mostrarMenuPrincipal();
            return new int[0];
        }
    }
    
    // Guarda un array de enteros en un archivo, separados por comas
    public static void guardarArchivo(int[] numeros, String nombreArchivo) {
        // Try-with-resources: cierra automáticamente el archivo
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombreArchivo))) {
            // Recorre cada número del array
            for (int i = 0; i < numeros.length; i++) {
                // Convierte el número a String y lo escribe
                bw.write(Integer.toString(numeros[i]));
                
                // Agrega coma después de cada número, excepto el último
                if (i < numeros.length - 1) bw.write(",");
            }
            // Confirma que el archivo fue creado
            System.out.println("Archivo ordenado generado: " + nombreArchivo);
            
        } catch (IOException e) {
            // Captura errores de escritura
            e.printStackTrace(); // Muestra el error
        }
    }
    // ------------------ Algoritmos de ordenamiento ------------------
    public static void burbuja(int[] arr) {
        for (int i = 0; i < arr.length-1; i++) {
            for (int j = 0; j < arr.length-i-1; j++) {
                if (arr[j] > arr[j+1]) {
                    int temp = arr[j];
                    arr[j] = arr[j+1];
                    arr[j+1] = temp;
                }
            }
        }
    }
    public static void countingSort(int[] arr) {
        int max = Arrays.stream(arr).max().getAsInt();
        int min = Arrays.stream(arr).min().getAsInt();
        int rango = max - min + 1;
        int[] conteo = new int[rango];
        for (int num : arr) conteo[num - min]++;
        int index = 0;
        for (int i = 0; i < rango; i++) {
            while (conteo[i]-- > 0) {
                arr[index++] = i + min;
            }
        }
    }
    public static void heapSort(int[] arr) {
        int n = arr.length;
        for (int i = n/2 - 1; i >= 0; i--) heapify(arr, n, i);
        for (int i = n-1; i > 0; i--) {
            int temp = arr[0]; arr[0] = arr[i]; arr[i] = temp;
            heapify(arr, i, 0);
        }
    }
    private static void heapify(int[] arr, int n, int i) {
        int largest = i, l = 2*i+1, r = 2*i+2;
        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;
        if (largest != i) {
            int swap = arr[i]; arr[i] = arr[largest]; arr[largest] = swap;
            heapify(arr, n, largest);
        }
    }
    public static void insercion(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i], j = i-1;
            while (j >= 0 && arr[j] > key) {
                arr[j+1] = arr[j]; j--;
            }
            arr[j+1] = key;
        }
    }
    public static void mergeSort(int[] arr, int izq, int der) {
        if (izq < der) {
            int mid = (izq+der)/2;
            mergeSort(arr, izq, mid);
            mergeSort(arr, mid+1, der);
            merge(arr, izq, mid, der);
        }
    }
    private static void merge(int[] arr, int izq, int mid, int der) {
        int n1 = mid-izq+1, n2 = der-mid;
        int[] L = new int[n1], R = new int[n2];
        for (int i=0; i<n1; i++) L[i] = arr[izq+i];
        for (int j=0; j<n2; j++) R[j] = arr[mid+1+j];
        int i=0,j=0,k=izq;
        while (i<n1 && j<n2) {
            if (L[i] <= R[j]) arr[k++] = L[i++];
            else arr[k++] = R[j++];
        }
        while (i<n1) arr[k++] = L[i++];
        while (j<n2) arr[k++] = R[j++];
    }
    public static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi-1);
            quickSort(arr, pi+1, high);
        }
    }
    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high], i = low-1;
        for (int j=low; j<high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int temp = arr[i]; arr[i] = arr[j]; arr[j] = temp;
            }
        }
        int temp = arr[i+1]; arr[i+1] = arr[high]; arr[high] = temp;
        return i+1;
    }
    public static void seleccion(int[] arr) {
        for (int i=0; i<arr.length-1; i++) {
            int min = i;
            for (int j=i+1; j<arr.length; j++) {
                if (arr[j] < arr[min]) min = j;
            }
            int temp = arr[min]; arr[min] = arr[i]; arr[i] = temp;
        }
    }
    public static void shellSort(int[] arr) {
        int n = arr.length;
        for (int gap = n/2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                int temp = arr[i];
                int j;
                for (j = i; j >= gap && arr[j-gap] > temp; j -= gap) {
                    arr[j] = arr[j-gap];
                }
                arr[j] = temp;
            }
        }
    }
}