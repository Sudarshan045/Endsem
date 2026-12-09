#include <iostream>
#include <vector>
using namespace std;

int main()
{
    int m, bit;
    cout << "Enter Encoded size : ";
    cin >> m;
    cout << "Enter Encoded bits : " << endl;
    vector<int> encoded;
    for (int i = 0; i < m; i++)
    {
        cin >> bit;
        encoded.push_back(bit);
    }
    
    int gen;
    cout << "Enter generator size : ";
    cin >> gen;

    vector<int> generator;
    cout << "Enter generator bits : " << endl;
    for (int i = 0; i < gen; i++)
    {
        cin >> bit;
        generator.push_back(bit);
    }
    
    cout << "Encoded : ";
    for (int i = 0; i < encoded.size(); i++)
    {
        cout << encoded[i];
    }
    cout << "\nDivisor : ";
    for (int i = 0; i < gen; i++)
    {
        cout << generator[i];
    }

    for (int i = 0; i <= m - gen; i++)
    {
        if (encoded[i] == 1)
        {
            for (int j = 0; j < gen; j++)
            {
                encoded[i + j] ^= generator[j];
            }
        }
    }

    cout << "\nRemainder : ";
    for (int i = m - gen + 1; i < m; i++)
    {
        cout << encoded[i];
    }

    bool isError = false;
    for (int i = 0; i < m; i++)
    {
        if (encoded[i] == 1)
        {
            isError = true;
            break;
        }
    }

    if (isError)
    {
        cout << "\nError in the Received msg" << endl;
    }
    else
    {
        cout << "\nNO Error in the Received msg" << endl;
    }
    
    return 0;
}

// Encoded : 1101010110101
// Divisor : 10011
// NO Error in the Received msg

// Encoded : 1101010110100
// Divisor : 10011
// Error in the Received msg
