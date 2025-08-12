package com.example.firebasecrudnoteapp
/*
    * Nama     : Fiqri Sepdian Hermawan Putra
    * NIM      : 10122909
    * Kelas    : IF-13k
    * */
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.firebasecrudnoteapp.data.NotesRepository
import com.example.firebasecrudnoteapp.ui.nav.AppNavGraph

import com.example.firebasecrudnoteapp.ui.theme.FirebaseCRUDnoteAppTheme

class MainActivity : ComponentActivity() {
    private val repository = NotesRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirebaseCRUDnoteAppTheme {
                AppNavGraph { repository }
            }
        }
    }
}
