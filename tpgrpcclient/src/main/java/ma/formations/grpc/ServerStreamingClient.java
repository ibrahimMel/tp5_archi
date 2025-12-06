package ma.formations.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

// Server streaming : une requête, plusieurs réponses émises par le serveur.
public class ServerStreamingClient {

  public static void main(String[] args) throws IOException {
    ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9999)
        .usePlaintext()
        .build();

    Calculator.ServerStreamRequest request = Calculator.ServerStreamRequest.newBuilder()
        .setA(10)
        .setB(20)
        .build();

    CalculatorServiceGrpc.CalculatorServiceStub stub = CalculatorServiceGrpc.newStub(channel);
    stub.getOperationStream(request, new StreamObserver<>() {
      @Override
      public void onNext(Calculator.ServerStreamResponse value) {
        System.out.printf("Server stream -> type: %s, a: %.2f, b: %.2f, result: %.2f%n",
            value.getType(), value.getA(), value.getB(), value.getResult());
      }

      @Override
      public void onError(Throwable t) {
        System.err.println("Erreur stream serveur : " + t.getMessage());
      }

      @Override
      public void onCompleted() {
        System.out.println("FIN...");
        channel.shutdown();
      }
    });

    // Empêche la fin du programme avant la complétion du flux serveur.
    System.in.read();
  }
}
