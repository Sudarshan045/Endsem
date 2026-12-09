#include <iostream>
#include <vector>
#include <cmath>
using namespace std;

int main() {
    int n;
    cout << "Enter total number of received bits (data + parity): ";
    cin >> n;

    vector<int> hamming(n + 1);
    cout << "Enter received bits: " << endl;
    for (int i = 1; i <= n; i++) {
        cin >> hamming[i];
    }

    int error_pos = 0;
    int r = 0;
    
     while (pow(2, r) <= n) {
        r++;
    }

     for (int p = 0; p < r; p++) {
        int position = pow(2, p);
        int parity = 0;

        for (int i = 1; i <= n; i++) {
            if (i & position) {
                parity ^= hamming[i];
            }
        }
         if (parity != 0) {
            error_pos += position;
        }
    }

    if (error_pos == 0) {
        cout << "\nNO Error in the Received codeword." << endl;
    } 
    else if (error_pos <= n) {
        cout << "\nError detected at position: " << error_pos << endl;
        
         hamming[error_pos] ^= 1; 
        
        cout << "Corrected Hamming Code: ";
        for (int i = 1; i <= n; i++) {
            cout << hamming[i] << " ";
        }
        cout << endl;
    } 
    else {
        
        cout << "\nMultiple bit errors detected or uncorrectable error. Calculated position: " << error_pos << endl;
    }

     cout << "Extracted Original Data: ";
    for (int i = 1; i <= n; i++) {
         if ((i & (i - 1)) != 0) {
            cout << hamming[i] << " ";
        }
    }
    cout << endl;

    return 0;
}