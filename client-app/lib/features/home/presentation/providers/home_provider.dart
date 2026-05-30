import 'package:flutter_riverpod/flutter_riverpod.dart';

final nearbyWorkerCountProvider = StateProvider<int>((ref) => 0);

// Location is a stub — real GPS will be added when google_maps_flutter is set up
class LatLng {
  final double latitude;
  final double longitude;
  const LatLng(this.latitude, this.longitude);
}

final currentLocationProvider = StateProvider<LatLng?>((ref) => null);
