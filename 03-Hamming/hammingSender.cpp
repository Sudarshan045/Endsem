#include <iostream>
#include <vector>
#include <cmath>
using namespace std;

int main() {
    int m;
    cout << "Enter number of data bits: ";
    cin >> m;

    vector<int> data(m);
    cout << "Enter data bits: " << endl;
    for (int i = 0; i < m; i++) {
        cin >> data[i];
    }

    int r = 0;
    while (pow(2, r) < m + r + 1) {
        r++;
    }

    int n = m + r;
    vector<int> hamming(n + 1);
    int j = 0;

    for (int i = 1; i <= n; i++) {
        if ((i & (i - 1)) != 0) {  
            hamming[i] = data[j++];
        }
    }

    for (int p = 0; p < r; p++) {
        int position = pow(2, p);
        int parity = 0;

        for (int i = 1; i <= n; i++) {
            if (i & position) {
                parity ^= hamming[i];
            }
        }
        hamming[position] = parity;
    }

    cout << "Transmitted Hamming Code: ";
    for (int i = 1; i <= n; i++) {
        cout << hamming[i] << " ";
    }
    cout << endl;

    return 0;
}