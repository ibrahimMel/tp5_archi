package ma.formations.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

// Unary : une requête, une réponse.
public class UnaryModelClient {

  public static void main(String[] args) {
    ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9999)
        .usePlaintext()
        .build();

    CalculatorServiceGrpc.CalculatorServiceBlockingStub blockingStub =
        CalculatorServiceGrpc.newBlockingStub(channel);

    Calculator.UnaryRequest request = Calculator.UnaryRequest.newBuilder()
        .setA(15)
        .setB(35)
        .build();

    Calculator.UnaryResponse response = blockingStub.sum(request);
    System.out.printf("Unary response -> a: %.2f, b: %.2f, result: %.2f%n",
        response.getA(), response.getB(), response.getResult());

    channel.shutdown();
  }
}
