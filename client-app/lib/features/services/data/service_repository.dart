import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'models/service_model.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/network/api_endpoints.dart';

final serviceRepositoryProvider =
    Provider((ref) => ServiceRepository(ref.watch(dioClientProvider)));

class ServiceRepository {
  final DioClient _client;
  ServiceRepository(this._client);

  Future<List<ServiceModel>> getServices() async {
    final data = await _client.get<List<dynamic>>(ApiEndpoints.services);
    return data.map((e) => ServiceModel.fromJson(e as Map<String, dynamic>)).toList();
  }
}
