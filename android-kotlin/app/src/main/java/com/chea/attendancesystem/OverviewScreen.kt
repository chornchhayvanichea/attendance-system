package com.chea.attendancesystem.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun OverviewScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Text(
            text = "Friday, 27 November 2026",
            fontSize = 11.sp,
            color = Color(0xFF667174),
            modifier = Modifier.padding(
                start = 20.dp,
                top = 24.dp
            )
        )

        Text(
            text = "Overview",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202B2D),
            modifier = Modifier.padding(
                start = 20.dp,
                top = 6.dp
            )
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.padding(start = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "0",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B2D)
            )

            Text(
                text = " / 3",
                fontSize = 20.sp,
                color = Color(0xFF667174),
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        Text(
            text = "classes marked today",
            fontSize = 11.sp,
            color = Color(0xFF667174),
            modifier = Modifier.padding(start = 20.dp, top = 2.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Quick actions",
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF667174),
            modifier = Modifier.padding(start = 20.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
        ) {
            // Mark attendance
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFF126F78))
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Mark attendance",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Next: Maple",
                    fontSize = 10.sp,
                    color = Color.White
                )
            }

            // View report
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "View report",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202B2D)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Attendance by class",
                    fontSize = 10.sp,
                    color = Color(0xFF667174)
                )

            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Today's classes",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202B2D),
            modifier = Modifier.padding(start = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Your scheduled classes",
            fontSize = 11.sp,
            color = Color(0xFF667174),
            modifier = Modifier.padding(start = 20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

// Maple card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(Color(0xFFF5F8F8), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Maple",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B2D)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "9:00 AM - 10:00 AM",
                fontSize = 11.sp,
                color = Color(0xFF667174)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFD69E2E), RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Attendance not marked",
                    fontSize = 11.sp,
                    color = Color(0xFFB7791F)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

// Oak card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(Color(0xFFF5F8F8), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Oak",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B2D)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "10:30 AM - 11:30 AM",
                fontSize = 11.sp,
                color = Color(0xFF667174)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFD69E2E), RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Attendance not marked",
                    fontSize = 11.sp,
                    color = Color(0xFFB7791F)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

// Pine card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(Color(0xFFF5F8F8), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Pine",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202B2D)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "1:00 PM - 2:00 PM",
                fontSize = 11.sp,
                color = Color(0xFF667174)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFD69E2E), RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Attendance not marked",
                    fontSize = 11.sp,
                    color = Color(0xFFB7791F)
                )
            }
        }
    }
}