import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/network/api_endpoints.dart';

final reviewRepositoryProvider =
    Provider((ref) => ReviewRepository(ref.watch(dioClientProvider)));

class ReviewRepository {
  final DioClient _client;
  ReviewRepository(this._client);

  Future<void> submitReview(String orderId, int rating, String? comment) =>
      _client.post(ApiEndpoints.reviews, data: {
        'orderId': orderId,
        'rating': rating,
        if (comment != null && comment.isNotEmpty) 'comment': comment,
      });

  Future<void> openDispute(String orderId, String reason, List<String> evidenceUrls, String? description) =>
      _client.post(ApiEndpoints.disputes, data: {
        'orderId': orderId,
        'reason': reason,
        'evidenceUrls': evidenceUrls,
        if (description != null) 'description': description,
      });
}
