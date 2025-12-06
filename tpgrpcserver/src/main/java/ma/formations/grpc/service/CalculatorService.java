package ma.formations.grpc.service;

import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

/**
 * Implémente les quatre modèles de communication gRPC :
 * - Unary : le client envoie une requête, le serveur renvoie une seule réponse.
 * - Server streaming : le client envoie une requête, le serveur renvoie un flux de réponses.
 * - Client streaming : le client envoie un flux, le serveur répond une seule fois à la fin.
 * - Bidirectional streaming : flux des deux côtés, chaque message est traité immédiatement.
 */
public class CalculatorService extends CalculatorServiceGrpc.CalculatorServiceImplBase {

  // Unary : somme simple de deux nombres.
  @Override
  public void sum(Calculator.UnaryRequest request,
                  StreamObserver<Calculator.UnaryResponse> responseObserver) {
    double a = request.getA();
    double b = request.getB();
    double result = a + b;

    Calculator.UnaryResponse response = Calculator.UnaryResponse.newBuilder()
        .setA(a)
        .setB(b)
        .setResult(result)
        .build();

    responseObserver.onNext(response);
    responseObserver.onCompleted();
  }

  // Server streaming : envoie plusieurs opérations calculées à intervalle régulier.
  @Override
  public void getOperationStream(Calculator.ServerStreamRequest request,
                                 StreamObserver<Calculator.ServerStreamResponse> responseObserver) {
    double a = request.getA();
    double b = request.getB();

    Timer timer = new Timer();
    timer.scheduleAtFixedRate(new TimerTask() {
      private int counter = 0;

      @Override
      public void run() {
        counter++;
        Calculator.ServerStreamResponse.Builder builder = Calculator.ServerStreamResponse.newBuilder()
            .setA(a)
            .setB(b);

        switch (counter) {
          case 1 -> {
            builder.setResult(a + b).setType("a + b");
          }
          case 2 -> {
            builder.setResult(a - b).setType("a - b");
          }
          case 3 -> {
            builder.setResult(a * b).setType("a * b");
          }
          case 4 -> {
            builder.setResult(a / b).setType("a / b");
          }
          case 5 -> {
            double sum = a + b;
            builder.setResult(sum * sum).setType("(a + b)*(a + b)");
          }
          default -> {
            builder.setResult(-1).setType("No operation is performed by the server");
          }
        }

        responseObserver.onNext(builder.build());

        if (counter >= 10) {
          responseObserver.onCompleted();
          timer.cancel();
        }
      }
    }, 0, 1000);
  }

  // Client streaming : agrège les valeurs reçues et renvoie la somme et la liste.
  @Override
  public StreamObserver<Calculator.ClientStreamRequest> performStream(
      StreamObserver<Calculator.ClientStreamResponse> responseObserver) {
    return new StreamObserver<>() {
      private final List<Double> received = new ArrayList<>();
      private double result = 0;

      @Override
      public void onNext(Calculator.ClientStreamRequest value) {
        double a = value.getA();
        received.add(a);
        result += a;
      }

      @Override
      public void onError(Throwable t) {
        responseObserver.onError(t);
      }

      @Override
      public void onCompleted() {
        Calculator.ClientStreamResponse response = Calculator.ClientStreamResponse.newBuilder()
            .setResult(result)
            .addAllReceivedData(received)
            .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
      }
    };
  }

  // Bidirectional streaming : répond pour chaque message avec le carré du nombre reçu.
  @Override
  public StreamObserver<Calculator.BidirectionalStreamRequest> fullStream(
      StreamObserver<Calculator.BidirectionalStreamResponse> responseObserver) {
    return new StreamObserver<>() {
      @Override
      public void onNext(Calculator.BidirectionalStreamRequest value) {
        double a = value.getA();
        double result = Math.pow(a, 2);
        Calculator.BidirectionalStreamResponse response = Calculator.BidirectionalStreamResponse
            .newBuilder()
            .setResult(result)
            .build();
        responseObserver.onNext(response);
      }

      @Override
      public void onError(Throwable t) {
        responseObserver.onError(t);
      }

      @Override
      public void onCompleted() {
        responseObserver.onCompleted();
      }
    };
  }
}
