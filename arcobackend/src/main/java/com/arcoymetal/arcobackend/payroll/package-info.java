@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {
        "employee::api",
        "timeattendance::api",
        "shared::persistence",
        "shared::web",
        "shared::security"
    }
)
package com.arcoymetal.arcobackend.payroll;
