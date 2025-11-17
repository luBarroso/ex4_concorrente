/* Disciplina: Programacao Concorrente */
/* Prof.: Silvana Rossetto */
/* Laboratório: 11 */
/* Codigo: Exemplo de uso de futures */
/* -------------------------------------------------------------------*/

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import java.util.ArrayList;
import java.util.List;


//classe runnable
class MyCallable implements Callable<Long> {
  //construtor
  MyCallable() {}
 
  //método para execução
  public Long call() throws Exception {
    long s = 0;
    for (long i=1; i<=100; i++) {
      s++;
    }
    return s;
  }
}

/**
 * classe do para implementar verificação de número primo
 */
class Primo implements Callable<Integer> {
  long n;
  
  //construtor
  Primo(long n) {
    this.n = n;
  }

  int ehPrimo(long n) {
    int i;

    if (n <= 1) return 0;
    if (n == 2) return 1;
    if (n % 2 == 0) return 0;
    for (i = 3; i < Math.sqrt(n) + 1; i += 2) {
      if (n % i == 0) return 0;
    }
    return 1;
  }
 
  //método para execução
  public Integer call() throws Exception {
    return ehPrimo(this.n);
  }
}

//classe do método main
public class FutureHello  {
  private static final int N = 25;
  private static final int NTHREADS = 10;

  public static void main(String[] args) {
    //cria um pool de threads (NTHREADS)
    ExecutorService executor = Executors.newFixedThreadPool(NTHREADS);
    //cria uma lista para armazenar referencias de chamadas assincronas
    // List<Future<Long>> list = new ArrayList<Future<Long>>(); // Antigo
    List<Future<Integer>> list = new ArrayList<Future<Integer>>();

    for (int i = 0; i < N; i++) {
      // Callable<Long> worker = new MyCallable(); // Antigo
      Callable<Integer> worker = new Primo(i);

      /*submit() permite enviar tarefas Callable ou Runnable e obter um objeto Future para acompanhar o progresso e recuperar o resultado da tarefa*/
      // Future<Long> submit = executor.submit(worker); // Antigo
      Future<Integer> submit = executor.submit(worker);
      
      list.add(submit);
    }

    System.out.println(list.size());
    //pode fazer outras tarefas...

    //recupera os resultados e faz o somatório final
    long sum = 0;
    for (Future<Integer> future : list) {
      try {
        sum += future.get(); //bloqueia se a computação nao tiver terminado
      } catch (InterruptedException e) {
        e.printStackTrace();
      } catch (ExecutionException e) {
        e.printStackTrace();
      }
    }
    System.out.println("Primos entre 0 e " + (N-1) + " = " + sum);
    executor.shutdown();
  }
}
