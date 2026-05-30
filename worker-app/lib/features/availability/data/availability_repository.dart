import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final availabilityRepositoryProvider =
    Provider((ref) => AvailabilityRepository(ref.watch(dioClientProvider)));

class AvailabilityRepository {
  final DioClient _client;
  AvailabilityRepository(this._client);

  Future<void> setOnline(bool online) =>
      _client.patch(ApiEndpoints.workerStatus, data: {'online': online});

  Future<void> reactivate() =>
      _client.post<dynamic>(ApiEndpoints.workerReactivate);
}
