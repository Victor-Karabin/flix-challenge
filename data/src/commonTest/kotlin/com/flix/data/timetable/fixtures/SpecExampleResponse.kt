package com.flix.data.timetable.fixtures

internal const val SPEC_EXAMPLE_RESPONSE = """
{
  "rides": [
    {
      "id": "fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd",
      "status": {
        "scheduled_timestamp": "2026-03-05T16:00:00Z"
      },
      "line": {
        "code": "N160",
        "direction": "Trieste (Autostazione)",
        "name": "Berlin - Trieste",
        "trip_number": 4,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      }
    }
  ],
  "station": {
    "id": "dcbaaee6-9603-11e6-9066-549f350fcb0c",
    "name": "Berlin central bus station",
    "timezone": "Europe/Berlin",
    "description": "Gate information available here: https://zob.berlin/en/fahrgaeste#abfahrten",
    "coordinates": {
      "latitude": 52.507171,
      "longitude": 13.279399
    }
  }
}
"""
