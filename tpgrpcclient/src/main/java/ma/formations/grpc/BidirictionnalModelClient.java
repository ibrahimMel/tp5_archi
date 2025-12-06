package ma.formations.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.util.Timer;
import java.util.TimerTask;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

// Bidirectional streaming : flux simultané client/serveur avec réponse immédiate.
public class BidirictionnalModelClient {

  public static void main(String[] args) {
    ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9999)
        .usePlaintext()
        .build();

    CalculatorServiceGrpc.CalculatorServiceStub stub = CalculatorServiceGrpc.newStub(channel);

    StreamObserver<Calculator.BidirectionalStreamResponse> responseObserver = new StreamObserver<>() {
      @Override
      public void onNext(Calculator.BidirectionalStreamResponse value) {
        System.out.printf("Bidirectional -> result: %.2f%n########%n", value.getResult());
      }

      @Override
      public void onError(Throwable t) {
        System.err.println("Erreur bidirectionnelle : " + t.getMessage());
      }

      @Override
      public void onCompleted() {
        System.out.println("FIN");
        channel.shutdown();
      }
    };

    StreamObserver<Calculator.BidirectionalStreamRequest> requestObserver =
        stub.fullStream(responseObserver);

    Timer timer = new Timer();
    timer.scheduleAtFixedRate(new TimerTask() {
      private int counter = 0;

      @Override
      public void run() {
        counter++;
        double value = Math.random() * 100;
        Calculator.BidirectionalStreamRequest request = Calculator.BidirectionalStreamRequest
            .newBuilder()
            .setA(value)
            .build();
        System.out.printf("Envoi bidirectionnel #%d -> a: %.2f%n", counter, value);
        requestObserver.onNext(request);

        if (counter >= 10) {
          requestObserver.onCompleted();
          timer.cancel();
        }
      }
    }, 0, 1000);
  }
}
