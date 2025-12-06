package ma.formations.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.util.Timer;
import java.util.TimerTask;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

// Client streaming : plusieurs requêtes envoyées, une seule réponse finale par le serveur.
public class ClientStreamingClient {

  public static void main(String[] args) {
    ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9999)
        .usePlaintext()
        .build();

    CalculatorServiceGrpc.CalculatorServiceStub stub = CalculatorServiceGrpc.newStub(channel);

    StreamObserver<Calculator.ClientStreamResponse> responseObserver = new StreamObserver<>() {
      @Override
      public void onNext(Calculator.ClientStreamResponse value) {
        System.out.printf("Client stream -> somme: %.2f, reçus: %s%n",
            value.getResult(), value.getReceivedDataList());
      }

      @Override
      public void onError(Throwable t) {
        System.err.println("Erreur stream client : " + t.getMessage());
      }

      @Override
      public void onCompleted() {
        System.out.println("END");
        channel.shutdown();
      }
    };

    StreamObserver<Calculator.ClientStreamRequest> requestObserver = stub.performStream(responseObserver);

    Timer timer = new Timer();
    timer.scheduleAtFixedRate(new TimerTask() {
      private int counter = 0;

      @Override
      public void run() {
        counter++;
        double randomValue = Math.random() * 10;
        Calculator.ClientStreamRequest request = Calculator.ClientStreamRequest.newBuilder()
            .setA(randomValue)
            .build();
        System.out.printf("Envoi client stream #%d -> a: %.2f%n", counter, randomValue);
        requestObserver.onNext(request);

        if (counter >= 10) {
          requestObserver.onCompleted();
          timer.cancel();
        }
      }
    }, 0, 1000);
  }
}
