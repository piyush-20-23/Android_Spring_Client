package com.example.springclient

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.springclient.model.Customer
import com.example.springclient.retrofit.CustomerApi
import com.example.springclient.retrofit.RetrofitService
import com.example.springclient.ui.theme.SpringClientTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SpringClientTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {

    // "list" or "add"
    var currentScreen by remember { mutableStateOf("list") }

    var customerList by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }

    val retrofitService = RetrofitService()
    val api = retrofitService.getRetrofit().create(CustomerApi::class.java)

    fun fetchAllCustomers() {
        isLoading = true
        statusMessage = ""
        api.getAllCustomers().enqueue(object : Callback<List<Customer>> {
            override fun onResponse(call: Call<List<Customer>>, response: Response<List<Customer>>) {
                isLoading = false
                if (response.isSuccessful) {
                    customerList = response.body() ?: emptyList()
                } else {
                    statusMessage = "Error: ${response.code()}"
                    Log.e("API", "Error: ${response.code()}")
                }
            }
            override fun onFailure(call: Call<List<Customer>>, t: Throwable) {
                isLoading = false
                statusMessage = "Failed: ${t.message}"
                Log.e("API", t.message ?: "Unknown error")
            }
        })
    }

    fun addCustomer(customer: Customer, onSuccess: () -> Unit) {
        isLoading = true
        statusMessage = ""
        api.save(customer).enqueue(object : Callback<Customer> {
            override fun onResponse(call: Call<Customer>, response: Response<Customer>) {
                isLoading = false
                if (response.isSuccessful) {
                    statusMessage = "Customer added successfully!"
                    onSuccess()
                } else {
                    statusMessage = "Error: ${response.code()}"
                }
            }
            override fun onFailure(call: Call<Customer>, t: Throwable) {
                isLoading = false
                statusMessage = "Failed: ${t.message}"
            }
        })
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp)
        ) {

            // ── Top Nav Buttons ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        currentScreen = "list"
                        fetchAllCustomers()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentScreen == "list")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("View All")
                }

                Button(
                    onClick = {
                        currentScreen = "add"
                        statusMessage = ""
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentScreen == "add")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Add Customer")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Status / Error Message ──
            if (statusMessage.isNotEmpty()) {
                Text(
                    text = statusMessage,
                    color = if (statusMessage.startsWith("Failed") || statusMessage.startsWith("Error"))
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // ── Loading Indicator ──
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            // ── Screen Content ──
            when (currentScreen) {
                "list" -> CustomerListScreen(customerList)
                "add"  -> AddCustomerScreen(
                    onSubmit = { customer ->
                        addCustomer(customer) {
                            // after success, go back to list and refresh
                            currentScreen = "list"
                            fetchAllCustomers()
                        }
                    }
                )
            }
        }
    }
}

// ── View All Customers ──────────────────────────────────────────
@Composable
fun CustomerListScreen(customerList: List<Customer>) {

    if (customerList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No customers found. Press \"View All\" to load.")
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(customerList) { cust ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${cust.firstName} ${cust.lastName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Email: ${cust.email}")
                    Text(text = "Phone: ${cust.phoneNumber}")
                    Text(text = "Age: ${cust.age}")
                }
            }
        }
    }
}

// ── Add Customer Form ───────────────────────────────────────────
@Composable
fun AddCustomerScreen(onSubmit: (Customer) -> Unit) {

    var firstName   by remember { mutableStateOf("") }
    var lastName    by remember { mutableStateOf("") }
    var email       by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var age         by remember { mutableStateOf("") }

    // simple validation errors
    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError  by remember { mutableStateOf(false) }
    var emailError     by remember { mutableStateOf(false) }
    var ageError       by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Text("Add New Customer", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it; firstNameError = false },
            label = { Text("First Name") },
            isError = firstNameError,
            supportingText = { if (firstNameError) Text("Required") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it; lastNameError = false },
            label = { Text("Last Name") },
            isError = lastNameError,
            supportingText = { if (lastNameError) Text("Required") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; emailError = false },
            label = { Text("Email") },
            isError = emailError,
            supportingText = { if (emailError) Text("Enter a valid email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = age,
            onValueChange = { age = it; ageError = false },
            label = { Text("Age") },
            isError = ageError,
            supportingText = { if (ageError) Text("Enter a valid age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // validate
                firstNameError = firstName.isBlank()
                lastNameError  = lastName.isBlank()
                emailError     = !email.contains("@")
                ageError       = age.toIntOrNull() == null

                if (!firstNameError && !lastNameError && !emailError && !ageError) {
                    val customer = Customer().apply {
                        setFirstName(firstName.trim())
                        setLastName(lastName.trim())
                        setEmail(email.trim())
                        setPhoneNumber(phoneNumber.trim())
                        setAge(age.toInt())
                    }
                    onSubmit(customer)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }
    }
}