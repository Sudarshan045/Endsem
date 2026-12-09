#include <iostream>
#include <string>

using namespace std;

void printHeader(const string& bin) {
    cout << "     ";
    for (char c : bin) {
        cout << "    " << c << "     ";
    }
    cout << "\n";
}

void Unipolar(const string& bin) {
    cout << "Unipolar NRZ:\n";
    printHeader(bin);
    cout << "ans: ";
    for (char c : bin) {
        if (c == '1') cout << "``````````";
        else cout << "----------";
    }
    cout << "\n\n";
}

void Polar_NRZ_L(const string& bin) {
    cout << "Polar NRZ-L:\n";
    printHeader(bin);
    cout << "ans: ";
    for (char c : bin) {
        if (c == '1') cout << "__________";
        else cout << "``````````";
    }
    cout << "\n\n";
}

void Polar_NRZ_I(const string& bin) {
    cout << "Polar NRZ-I:\n";
    printHeader(bin);
    cout << "ans: ";
    bool high = true;
    for (char c : bin) {
        if (c == '1') high = !high;
        
        if (high) cout << "``````````";
        else cout << "__________";
    }
    cout << "\n\n";
}

void Bipolar(const string& bin) {
    cout << "Bipolar (AMI):\n";
    printHeader(bin);
    cout << "ans: ";
    bool positive = true;
    for (char c : bin) {
        if (c == '0') {
            cout << "----------";
        } else {
            if (positive) cout << "``````````";
            else cout << "__________";
            positive = !positive;
        }
    }
    cout << "\n\n";
}

void Manchester(const string& bin) {
    cout << "Manchester:\n";
    printHeader(bin);
    cout << "ans: ";
    for (char c : bin) {
        if (c == '0') cout << "`````|____";
        else cout << "_____|````";
    }
    cout << "\n\n";
}

void Differential_Manchester(const string& bin) {
    cout << "Differential Manchester:\n";
    printHeader(bin);
    cout << "ans: ";
    bool high = false;
    for (char c : bin) {
        if (c == '0') high = !high;

        if (high) cout << "`````|____";
        else cout << "_____|````";

        high = !high;
    }
    cout << "\n\n";
}

int main() {
    string bin;

    while (true) {
        cout << "========================================\n";
        cout << "Enter Binary String (or type 'exit' to quit): ";
        cin >> bin;

        if (bin == "exit" || bin == "Exit") {
            break;
        }

        bool valid = true;
        for(char c : bin) {
            if(c != '0' && c != '1') {
                valid = false;
                break;
            }
        }
        
        if(!valid) {
            cout << "Error: Please enter a valid binary string containing only 0s and 1s.\n\n";
            continue;
        }

        cout << "\n--- ENCODING RESULTS ---\n\n";
        Unipolar(bin);
        Polar_NRZ_L(bin);
        Polar_NRZ_I(bin);
        Bipolar(bin);
        Manchester(bin);
        Differential_Manchester(bin);
    }

    return 0;
}