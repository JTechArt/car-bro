import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:worker_app/core/network/dio_client.dart';
import 'package:worker_app/features/active_order/data/evidence_upload_repository.dart';

@GenerateMocks([DioClient])
import 'evidence_upload_test.mocks.dart';

void main() {
  late MockDioClient mockClient;
  late EvidenceUploadRepository repository;

  setUp(() {
    mockClient = MockDioClient();
    repository = EvidenceUploadRepository(mockClient);
  });

  test('getUploadUrl calls correct endpoint', () async {
    when(mockClient.post<Map<String, dynamic>>(any, data: anyNamed('data')))
        .thenAnswer((_) async => {'uploadUrl': 'https://s3.presigned.url/file.jpg'});

    final url = await repository.getUploadUrl('order1', 'photo.jpg');
    expect(url, 'https://s3.presigned.url/file.jpg');
  });

  test('registerEvidenceUrl posts to correct endpoint', () async {
    when(mockClient.post(any, data: anyNamed('data'))).thenAnswer((_) async => null);

    await repository.registerEvidenceUrl('order1', 'https://s3/photo.jpg');
    verify(mockClient.post('/api/orders/order1/evidence',
        data: {'url': 'https://s3/photo.jpg'})).called(1);
  });
}
