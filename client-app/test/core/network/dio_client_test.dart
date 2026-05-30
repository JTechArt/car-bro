import 'package:flutter_test/flutter_test.dart';
import 'package:client_app/core/network/network_exception.dart';

void main() {
  test('NetworkException fromResponse extracts message', () {
    final e = NetworkException.fromResponse(400, {'message': 'Phone required'});
    expect(e.message, 'Phone required');
    expect(e.statusCode, 400);
  });

  test('NetworkException with non-map data uses fallback message', () {
    final e = NetworkException.fromResponse(500, 'Internal Error');
    expect(e.message, 'Request failed');
  });
}
