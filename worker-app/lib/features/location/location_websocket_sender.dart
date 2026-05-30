import 'dart:async';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:geolocator/geolocator.dart';
import 'location_service.dart';
import '../../core/network/dio_client.dart';
import '../../core/network/api_endpoints.dart';

final locationSenderProvider = Provider<LocationWebSocketSender>(
    (ref) => LocationWebSocketSender(
      ref.watch(locationServiceProvider),
      ref.watch(dioClientProvider),
    ));

class LocationWebSocketSender {
  final LocationService _locationService;
  final DioClient _client;
  StreamSubscription<Position>? _subscription;

  LocationWebSocketSender(this._locationService, this._client);

  void start() {
    _subscription = _locationService.startTracking().listen((position) {
      // Send location update to backend via REST (WebSocket can be added later)
      _client.patch(ApiEndpoints.workerLocation, data: {
        'lat': position.latitude,
        'lng': position.longitude,
      }).catchError((_) {}); // swallow errors — location updates are best-effort
    });
  }

  void stop() {
    _subscription?.cancel();
    _locationService.stopTracking();
  }
}
