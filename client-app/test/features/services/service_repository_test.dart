import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:client_app/core/network/dio_client.dart';
import 'package:client_app/features/services/data/service_repository.dart';
import 'package:client_app/features/services/data/models/service_model.dart';

@GenerateMocks([DioClient])
import 'service_repository_test.mocks.dart';

void main() {
  late MockDioClient mockClient;
  late ServiceRepository repository;

  setUp(() {
    mockClient = MockDioClient();
    repository = ServiceRepository(mockClient);
  });

  test('getServices returns parsed service list', () async {
    when(mockClient.get<List<dynamic>>(any)).thenAnswer((_) async => [
      {'id': 's1', 'name': 'Quick Wash', 'description': 'Basic exterior',
       'type': 'FIXED', 'price': 3500, 'currency': 'AMD', 'durationMinutes': 20, 'isActive': true}
    ]);

    final services = await repository.getServices();
    expect(services, hasLength(1));
    expect(services.first.name, 'Quick Wash');
    expect(services.first.price, 3500.0);
    expect(services.first.type, ServiceType.fixed);
  });
}
