import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/location/location_service.dart';

void main() {
  test('LocationService can be instantiated', () {
    final service = LocationService();
    expect(service, isNotNull);
    // stopTracking on a service that never started is a no-op
    service.stopTracking();
  });
}
