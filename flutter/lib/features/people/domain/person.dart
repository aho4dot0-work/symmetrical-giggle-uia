import 'package:flutter/material.dart';

class Person {
  const Person({
    required this.id,
    required this.name,
    required this.initials,
    required this.role,
    required this.avatarColor,
    this.isOnline = false,
    this.mutualConnections = 0,
  });

  final String id;
  final String name;
  final String initials;
  final String role;
  final Color avatarColor;
  final bool isOnline;
  final int mutualConnections;
}
