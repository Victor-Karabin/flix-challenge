package com.flix.data.timetable.fixtures

internal const val TRIMMED_REAL_DEPARTURES_RESPONSE = """
{
  "rides": [
    {
      "id": "08168a0e-83a4-4f4d-bcd4-9855fba76263",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": false,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:19:28Z",
          "deviation_seconds": 5968,
          "reason": null,
          "deviation_class": "LATE",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:41:30Z"
        },
        "scheduled_timestamp": "2026-12-14T14:40:00Z"
      },
      "platform": null,
      "line": {
        "code": "N3216",
        "direction": "Kyiv (Central Bus Station)",
        "name": "Kharkiv/Kyiv - Berlin - Frankfurt",
        "trip_number": 2,
        "means_of_transport": "BUS",
        "brand": null
      },
      "brand": null
    },
    {
      "id": "698ad3d6-408e-4c4e-b24e-99da73f94ad2",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": false,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T17:45:57Z",
          "deviation_seconds": 6357,
          "reason": null,
          "deviation_class": "LATE",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T10:37:58Z"
        },
        "scheduled_timestamp": "2026-12-14T16:00:00Z"
      },
      "platform": null,
      "line": {
        "code": "N3217",
        "direction": "Chernihiv (Chernihiv-1 Bus Station)",
        "name": "Chernihiv - Berlin - Cologne",
        "trip_number": 2,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "5b28e702-00b3-4d74-be86-c9ef2aa8b2cb",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": true,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:00:00Z",
          "deviation_seconds": 0,
          "reason": null,
          "deviation_class": "ON_TIME",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:44:07Z"
        },
        "scheduled_timestamp": "2026-12-14T16:00:00Z"
      },
      "platform": null,
      "line": {
        "code": "N160",
        "direction": "Trieste (Autostazione)",
        "name": "Copenhagen - Berlin - Trieste",
        "trip_number": 4,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "4d968210-acee-4ae1-a23c-a9a8745f97dc",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": false,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:46:14Z",
          "deviation_seconds": 2774,
          "reason": null,
          "deviation_class": "LATE",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:50:29Z"
        },
        "scheduled_timestamp": "2026-12-14T16:00:00Z"
      },
      "platform": null,
      "line": {
        "code": "1322",
        "direction": "Flensburg central train station",
        "name": "Warsaw - Berlin - Flensburg",
        "trip_number": 77,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "84fabe2c-55e0-43f6-9521-5b14af693bf2",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": false,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:20:00Z",
          "deviation_seconds": 0,
          "reason": null,
          "deviation_class": "ON_TIME",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:44:07Z"
        },
        "scheduled_timestamp": "2026-12-14T16:20:00Z"
      },
      "platform": null,
      "line": {
        "code": "N1338",
        "direction": "Medyka, Border Crossing",
        "name": "Medyka - Berlin - Luxembourg",
        "trip_number": 2,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "0be72dcc-9169-4384-96d8-c21e590b884c",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": true,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:20:00Z",
          "deviation_seconds": 0,
          "reason": null,
          "deviation_class": "ON_TIME",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:42:05Z"
        },
        "scheduled_timestamp": "2026-12-14T16:20:00Z"
      },
      "platform": null,
      "line": {
        "code": "N1385",
        "direction": "Rome Tiburtina Bus station",
        "name": "Gdańsk - Munich - Rome",
        "trip_number": 2,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "36200d85-70dc-4540-a76a-0fb0367df6d1",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": false,
        "progress": null,
        "deviation": {
          "deviation_timestamp": "2026-12-14T16:28:17Z",
          "deviation_seconds": 497,
          "reason": null,
          "deviation_class": "ON_TIME",
          "deviation_type": "ESTIMATED",
          "updated_at": "2026-12-14T15:41:18Z"
        },
        "scheduled_timestamp": "2026-12-14T16:20:00Z"
      },
      "platform": null,
      "line": {
        "code": "144",
        "direction": "Gorzów Wielkopolski, Main Station",
        "name": "Gorzow Wielkopolski - Emden",
        "trip_number": 2,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "5b645849-08c2-42d0-87af-bfe90d9b190f",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": null,
        "progress": null,
        "deviation": null,
        "scheduled_timestamp": "2026-12-14T16:20:00Z"
      },
      "platform": null,
      "line": {
        "code": "057",
        "direction": "Szczecin, Bus Station",
        "name": "Koszalin/Szczecin - Berlin",
        "trip_number": 91,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "a4510706-d87a-49d8-9f3a-da067c852457",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": null,
        "progress": null,
        "deviation": null,
        "scheduled_timestamp": "2026-12-14T16:30:00Z"
      },
      "platform": null,
      "line": {
        "code": "050",
        "direction": "Hamburg central bus station",
        "name": "Hamburg - Berlin",
        "trip_number": 3,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "3048d433-7fa8-4f5f-9ba8-493647facfd3",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": null,
        "progress": null,
        "deviation": null,
        "scheduled_timestamp": "2026-12-14T17:00:00Z"
      },
      "platform": null,
      "line": {
        "code": "1327",
        "direction": "Lodz, Bus Station",
        "name": "Lodz - Poznan - Berlin",
        "trip_number": 8,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    },
    {
      "id": "2a4268db-1104-4bd2-b190-9ab2c8088049",
      "status": {
        "segment": null,
        "next_stop_sequence": null,
        "has_arrived_at_next_stop": null,
        "progress": null,
        "deviation": null,
        "scheduled_timestamp": "2026-12-14T17:00:00Z"
      },
      "platform": null,
      "line": {
        "code": "N132",
        "direction": "Prague (Central Bus Station Florenc)",
        "name": "Oslo - Prague",
        "trip_number": 4,
        "means_of_transport": "BUS",
        "brand": {
          "id": "a18f138c-68fa-4b45-a42f-adb0378e10d3",
          "name": "FlixBus"
        }
      },
      "brand": null
    }
  ],
  "station": {
    "id": "dcbaaee6-9603-11e6-9066-549f350fcb0c",
    "name": "Berlin central bus station",
    "timezone": "Europe/Berlin",
    "description": "Gate information available here: https://zob.berlin/en",
    "coordinates": {
      "latitude": 52.507171,
      "longitude": 13.279399
    }
  }
}
"""
