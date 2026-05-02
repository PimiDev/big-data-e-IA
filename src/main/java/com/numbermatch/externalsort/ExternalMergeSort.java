package com.numbermatch.externalsort;

import java.io.*;
import java.util.*;

public class ExternalMergeSort {


    static int maxNumeros = (512 * 1024 * 1024) / 4;

    public static void main(String[] args) throws IOException {

        String archivoEntrada = "src/main/input.dat";
        String archivoSalida  = "output.dat";

        List<String> temporales = faseParticion(archivoEntrada);
        faseMezcla(temporales, archivoSalida);

        for (String archivo : temporales) {
            new File(archivo).delete();
        }
    }
    static void verificar(String archivoSalida) throws IOException {
        DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivoSalida)));

        for (int i = 0; i < 50 && dis.available() > 0; i++) {
            System.out.println(dis.readInt());
        }

        dis.close();
    }
    static void generarArchivo(String nombre, long cuantos) throws IOException {
        System.out.println("Generando " + cuantos + " numeros aleatorios...");
        Random random = new Random();
        DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(nombre)));
        for (long i = 0; i < cuantos; i++) {
            dos.writeInt(random.nextInt());
        }
        dos.close();
        System.out.println("Archivo listo: " + nombre);
    }

    static List<String> faseParticion(String archivoEntrada) throws IOException {

        System.out.println("Fase 1: particion\n");

        //la particion genera archivos temporales que despues seran mezclados
        //aqui se guardaran
        List<String> temporales = new ArrayList<>();
        int numeroArchivo = 1;

        //file input abre el archivo y lee solamente por byte
        // buffered input toma los bytes leidos por bloques y los guarda en memoria
        //lo guardamos como data input pues podemos usar read int directamente
        DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivoEntrada)));

        //mientras haya numeros disponibles
        while (dis.available() > 0) {

            // leer pedazo de hasta 512 MB
            List<Integer> pedazo = new ArrayList<>();
            for (int i = 0; i < maxNumeros && dis.available() > 0; i++) {
                pedazo.add(dis.readInt());
            }

            // ordenar en RAM
            Collections.sort(pedazo);

            // guardar pedazo ordenado como archivo temporal
            String nombreTemp = "temp_" + numeroArchivo + ".dat";
            DataOutputStream dos = new DataOutputStream(
                    new BufferedOutputStream(new FileOutputStream(nombreTemp)));
            for (int numero : pedazo) {
                dos.writeInt(numero);
            }
            dos.close();

            System.out.println("Creado: " + nombreTemp + " (" + pedazo.size() + " numeros)");
            temporales.add(nombreTemp);
            numeroArchivo++;
        }
        //se cierra todo
        dis.close();
        System.out.println("Archivos temporales: " + temporales.size());
        return temporales;
    }

    static void faseMezcla(List<String> temporales, String archivoSalida) throws IOException {

        System.out.println("Fase 2: mezcla\n");

        int k = temporales.size();

        // Abrimos todos los archivos temporales al mismo tiempo
        DataInputStream[] streams = new DataInputStream[k];
        for (int i = 0; i < k; i++) {
            // Usamos buffers para que sea rapido
            streams[i] = new DataInputStream(
                    new BufferedInputStream(new FileInputStream(temporales.get(i))));
        }
        //esti representa el heap que nos comento la IA, pues se ordena de menor
        // a mayor automaticamente al guardarlo
        // a y b son dos elementos de la cola, comparamos la posicion 0 que es el numero
        PriorityQueue<int[]> colaPrioridad = new PriorityQueue<>(
                (a, b) -> Integer.compare(a[0], b[0])
        );

        // Metemos el primer numero de cada archivo para empezar
        for (int i = 0; i < k; i++) {
            if (streams[i].available() > 0) {
                int valor = streams[i].readInt();
                // guardamos valor y su indiece
                colaPrioridad.offer(new int[]{ valor, i });
            }
        }

        //en este archivo se guarda ordenado
        DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivoSalida)));

        // Mientras la cola tenga numeros
        while (!colaPrioridad.isEmpty()) {

            // Sacamos el objeto con el numero mas pequeño
            int[] minimo = colaPrioridad.poll();
            int valorActual = minimo[0];
            int deQueArchivoVino = minimo[1];

            // Lo escribimos en el archivo final
            dos.writeInt(valorActual);

            // De ese mismo archivo se intenta sacar el siguiente numero
            if (streams[deQueArchivoVino].available() > 0) {
                int siguienteValor = streams[deQueArchivoVino].readInt();
                colaPrioridad.offer(new int[]{ siguienteValor, deQueArchivoVino });
            }
        }

       //se debe cerrar todo
        dos.close();
        for (int i = 0; i < k; i++) {
            streams[i].close();
        }

        System.out.println("Mezcla terminada");
    }
}
