#include <iostream>
#include <string>
#include <vector>
using namespace std;

int main()
{
    string data, received;
    int parityChoice;

    cout << "Enter Data Bits: ";
    cin >> data;

    for (char bit : data)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid data. Enter only 0s and 1s.\n";
            return 1;
        }
    }

    cout << "Enter Parity Type:\n";
    cout << "1. Even Parity\n";
    cout << "2. Odd Parity\n";
    cout << "Enter choice: ";
    cin >> parityChoice;

    if (parityChoice != 1 && parityChoice != 2)
    {
        cout << "Invalid parity choice.\n";
        return 1;
    }

    int m = static_cast<int>(data.length());
    int r = 0;

    while ((1 << r) < (m + r + 1))
        r++;

    int n = m + r;

    vector<int> code(n + 1, 0);

    int dataIndex = 0;

    for (int i = 1; i <= n; i++)
    {
        if ((i & (i - 1)) != 0) 
        {
            code[i] = data[dataIndex] - '0';
            dataIndex++;
        }
    }

    for (int p = 0; p < r; p++)
    {
        int pos = 1 << p;
        int count = 0;

        for (int i = 1; i <= n; i++)
        {
            if ((i & pos) != 0)
                count += code[i];
        }

        if (parityChoice == 1) 
            code[pos] = count % 2;
        else                   
            code[pos] = (count % 2 == 0) ? 1 : 0;
    }

    cout << "\nHamming Code: ";
    for (int i = 1; i <= n; i++)
        cout << code[i];

    cout << "\n\nEnter Received Code: ";
    cin >> received;

    if (static_cast<int>(received.length()) != n)
    {
        cout << "Invalid received code length. Expected " << n << " bits.\n";
        return 1;
    }

    for (char bit : received)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid received code. Enter only 0s and 1s.\n";
            return 1;
        }
    }

    for (int i = 1; i <= n; i++)
        code[i] = received[i - 1] - '0';

    int errorPosition = 0;

    for (int p = 0; p < r; p++)
    {
        int pos = 1 << p;
        int count = 0;

        for (int i = 1; i <= n; i++)
        {
            if ((i & pos) != 0)
                count += code[i];
        }

        bool parityError;

        if (parityChoice == 1) 
            parityError = (count % 2 != 0);
        else                
            parityError = (count % 2 == 0);

        if (parityError)
            errorPosition += pos;
    }

    if (errorPosition == 0)
    {
        cout << "No Error Detected.\n";
    }
    else if (errorPosition > n)
    {
        cout << "Error detected, but it cannot be corrected as a single-bit error.\n";
    }
    else
    {
        cout << "Error Detected at Position: " << errorPosition << '\n';

        code[errorPosition] = 1 - code[errorPosition];

        cout << "Corrected Code: ";
        for (int i = 1; i <= n; i++)
            cout << code[i];
        cout << '\n';
    }

    return 0;
}