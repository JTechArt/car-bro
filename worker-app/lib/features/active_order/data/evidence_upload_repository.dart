import 'dart:io';
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/network/api_endpoints.dart';

final evidenceUploadRepositoryProvider =
    Provider((ref) => EvidenceUploadRepository(ref.watch(dioClientProvider)));

class EvidenceUploadRepository {
  final DioClient _client;
  EvidenceUploadRepository(this._client);

  Future<String> getUploadUrl(String orderId, String filename) async {
    final data = await _client.post<Map<String, dynamic>>(
        ApiEndpoints.orderEvidenceUploadUrl(orderId),
        data: {'filename': filename});
    return data['uploadUrl'] as String;
  }

  Future<void> uploadFile(String presignedUrl, File file) async {
    await Dio().put(
      presignedUrl,
      data: file.openRead(),
      options: Options(headers: {'Content-Length': await file.length()}),
    );
  }

  Future<void> registerEvidenceUrl(String orderId, String fileUrl) =>
      _client.post(ApiEndpoints.orderEvidence(orderId), data: {'url': fileUrl});
}
