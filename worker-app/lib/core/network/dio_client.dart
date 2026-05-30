import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'api_endpoints.dart';
import 'network_exception.dart';
import '../storage/secure_storage.dart';

final dioClientProvider = Provider<DioClient>((ref) => DioClient());

class DioClient {
  final Dio _dio;
  final SecureStorage _storage = SecureStorage();

  DioClient() : _dio = Dio(BaseOptions(baseUrl: ApiEndpoints.baseUrl)) {
    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: _addAuthHeader,
      onError: _handleError,
    ));
  }

  Future<void> _addAuthHeader(RequestOptions opts, RequestInterceptorHandler h) async {
    final token = await _storage.readAccessToken();
    if (token != null) opts.headers['Authorization'] = 'Bearer $token';
    h.next(opts);
  }

  Future<void> _handleError(DioException error, ErrorInterceptorHandler h) async {
    if (error.response?.statusCode == 401) {
      final refreshed = await _tryRefresh();
      if (refreshed) {
        final token = await _storage.readAccessToken();
        error.requestOptions.headers['Authorization'] = 'Bearer $token';
        final retry = await _dio.fetch(error.requestOptions);
        h.resolve(retry);
        return;
      }
      await _storage.clearTokens();
    }
    h.next(error);
  }

  Future<bool> _tryRefresh() async {
    final rt = await _storage.readRefreshToken();
    if (rt == null) return false;
    try {
      final resp = await Dio(BaseOptions(baseUrl: ApiEndpoints.baseUrl))
          .post(ApiEndpoints.refreshToken, data: {'refreshToken': rt});
      final data = resp.data['data'];
      await _storage.saveTokens(data['accessToken'], data['refreshToken']);
      return true;
    } catch (_) { return false; }
  }

  Future<T> get<T>(String path, {Map<String, dynamic>? q}) async {
    try { return (await _dio.get(path, queryParameters: q)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  Future<T> post<T>(String path, {dynamic data}) async {
    try { return (await _dio.post(path, data: data)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  Future<T> patch<T>(String path, {dynamic data}) async {
    try { return (await _dio.patch(path, data: data)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  NetworkException _map(DioException e) => e.response != null
      ? NetworkException.fromResponse(e.response!.statusCode!, e.response!.data)
      : NetworkException(e.message ?? 'Network error');
}
